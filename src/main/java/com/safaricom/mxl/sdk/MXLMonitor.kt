package com.safaricom.mxl.sdk

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.startup.Initializer
import com.safaricom.mxl.sdk.capture.*
import com.safaricom.mxl.sdk.di.MXLServiceLocator
import com.safaricom.mxl.sdk.model.config.MXLCredentials
import com.safaricom.mxl.sdk.model.enums.LogLevel
import com.safaricom.mxl.sdk.network.MXLHttpClientFactory
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

object MXLMonitor : Initializer<Unit> {

    private var initialised = false
    private var replayHook: ReplayHook? = null
    private var frameRateHook: FrameRateHook? = null
    private var resourceSamplerHook: ResourceSamplerHook? = null
    private var interactionHook: InteractionHook? = null
    private var crashCaptureHook: CrashCaptureHook? = null

    // App Startup Initializer Implementation
    override fun create(context: Context) {
        val appInfo = context.packageManager
            .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        val meta = appInfo.metaData ?: return

        val appId        = meta.getString("com.safaricom.mxl.APP_ID")        ?: return
        val clientId     = meta.getString("com.safaricom.mxl.CLIENT_ID")     ?: return
        val clientSecret = meta.getString("com.safaricom.mxl.CLIENT_SECRET") ?: return

        init(
            app         = context.applicationContext as Application,
            appId       = appId,
            credentials = MXLCredentials(
                clientId     = clientId,
                clientSecret = clientSecret
            )
        )
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()

    //  Manual Initialization
    fun init(app: Application, appId: String, credentials: MXLCredentials) {
        if (initialised) return
        initialised = true

        // Step 1: wire up the service locator
        MXLServiceLocator.init(app, appId, credentials)
        val sl = MXLServiceLocator

        // Step 2: boot sequence
        sl.sdkScope.launch {
            sl.jwtProvider.refresh()
        }
        sl.configViewModel.startPolling()

        // Observe kill-switch — stop all modules immediately if triggered
        sl.sdkScope.launch {
            sl.configViewModel.killSwitch.collect { killed ->
                if (killed) stopAllModules() else startAllModules(app)
            }
        }

        sl.transportViewModel.startFlushLoop()

        // Start all capture modules (if kill-switch is off)
        if (!sl.configViewModel.config.value.killSwitch) {
            startAllModules(app)
        }

        // Observe app foreground/background for SessionViewModel
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                sl.sessionViewModel.onForeground()
            }
            override fun onStop(owner: LifecycleOwner) {
                sl.sessionViewModel.onBackground()
            }
        })
    }

    // Custom Event API
    fun logEvent(name: String, attributes: Map<String, Any> = emptyMap()) =
        MXLServiceLocator.customEventViewModel.logEvent(name, attributes)

    fun log(level: LogLevel, tag: String, message: String,
            metadata: Map<String, Any> = emptyMap()) =
        MXLServiceLocator.customEventViewModel.log(level, tag, message, metadata)

    fun setUserId(userId: String) =
        MXLServiceLocator.sessionViewModel.setUserId(
            MXLServiceLocator.piiRedactor.redact(userId)
        )

    fun addBreadcrumb(category: String, message: String) =
        MXLServiceLocator.breadcrumbBuffer.add(
            category, MXLServiceLocator.piiRedactor.redact(message)
        )

    fun flush() = MXLServiceLocator.transportViewModel.flushNow()

    // Debug API: Fetch and print events to logcat
    fun debugPrintEvents() {
        MXLServiceLocator.sdkScope.launch {
            // Force log some test events to check if they appear
            logEvent("debug_click", mapOf("timestamp" to System.currentTimeMillis()))
            
            val events = MXLServiceLocator.eventQueueRepository.getBatch(100)
            Log.d("MXL_DEBUG", "--- Room Database Content (${events.size} items) ---")
            if (events.isEmpty()) {
                Log.d("MXL_DEBUG", "No events found in Room.")
            } else {
                events.forEach { event ->
                    Log.d("MXL_DEBUG", "[${event.eventType.uppercase()}] Payload: ${event.payload}")
                }
            }
            Log.d("MXL_DEBUG", "--- End of Room Dump ---")
        }
    }

    //  Consent
    fun optOut() {
        stopAllModules()
        MXLServiceLocator.transportViewModel.stopFlushLoop()
    }

    fun optIn() {
        val sl = MXLServiceLocator
        val app = (sl.appContext as Application).also {
            startAllModules(it)
        }
        sl.transportViewModel.startFlushLoop()
    }
    
    val httpClient: OkHttpClient by lazy {
        MXLHttpClientFactory.build(MXLServiceLocator.networkViewModel)
    }

    fun OkHttpClient.Builder.mxlInstrumented(): OkHttpClient.Builder {
        val hook = NetworkInterceptorHook(MXLServiceLocator.networkViewModel)
        return this
            .addInterceptor(hook)
            .eventListenerFactory(hook.buildEventListenerFactory())
    }

    private fun startAllModules(app: Application) {
        val sl  = MXLServiceLocator
        val cfg = sl.configViewModel.config.value

        Log.d("MXL_DEBUG", "Starting modules. Config: ${cfg.enabledModules}")

        if (cfg.enabledModules.crash) {
            crashCaptureHook = CrashCaptureHook(sl.crashViewModel).apply { install() }
            Log.d("MXL_DEBUG", "Crash module started")
        }
        if (cfg.enabledModules.performance) {
            frameRateHook = FrameRateHook(sl.performanceViewModel).apply { start() }
            resourceSamplerHook = ResourceSamplerHook(app, sl.performanceViewModel, sl.sdkScope).apply { start() }
            Log.d("MXL_DEBUG", "Performance module started")
        }
        if (cfg.enabledModules.interaction) {
            interactionHook = InteractionHook(app, sl.interactionViewModel).apply { install() }
            Log.d("MXL_DEBUG", "Interaction module started")
        }
        if (cfg.enabledModules.push) {
            MXLPushTracker.init(sl.pushViewModel)
        }
        
        if (cfg.enabledModules.replay) {
            replayHook = ReplayHook(app, sl.replayViewModel).apply { start() }
        }
    }

    private fun stopAllModules() {
        val sl = MXLServiceLocator
        
        crashCaptureHook?.uninstall()
        crashCaptureHook = null
        
        frameRateHook?.stop()
        frameRateHook = null
        
        resourceSamplerHook?.stop()
        resourceSamplerHook = null

        interactionHook?.uninstall()
        interactionHook = null

        MXLPushTracker.stop()

        sl.replayViewModel.stopCapture()
        replayHook?.stop()
        replayHook = null
    }
}
