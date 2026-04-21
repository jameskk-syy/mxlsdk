package com.safaricom.mxl.sdk.di

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.safaricom.mxl.sdk.db.MXLDatabase
import com.safaricom.mxl.sdk.infrastructure.BreadcrumbBuffer
import com.safaricom.mxl.sdk.infrastructure.JwtProvider
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.config.MXLCredentials
import com.safaricom.mxl.sdk.network.MXLApiService
import com.safaricom.mxl.sdk.network.MXLHttpClientFactory
import com.safaricom.mxl.sdk.otel.OtelProvider
import com.safaricom.mxl.sdk.repository.*
import com.safaricom.mxl.sdk.repository.impl.*
import com.safaricom.mxl.sdk.viewmodel.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MXLServiceLocator {

    lateinit var appContext: Context
    lateinit var appId: String
    private lateinit var credentials: MXLCredentials

    val sdkScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val gson: Gson = GsonBuilder().create()
    val piiRedactor = PIIRedactor()
    val breadcrumbBuffer = BreadcrumbBuffer()
    val otelProvider = OtelProvider()

    private val sharedPrefs: SharedPreferences by lazy {
        appContext.getSharedPreferences("mxl_sdk_prefs", Context.MODE_PRIVATE)
    }

    private val database: MXLDatabase by lazy {
        MXLDatabase.getInstance(appContext)
    }

    private val apiService: MXLApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.mxl.safaricom.co.ke/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(MXLHttpClientFactory.buildInternal())
            .build()
            .create(MXLApiService::class.java)
    }

    val jwtProvider: JwtProvider by lazy {
        JwtProvider(apiService, credentials, sharedPrefs)
    }

    // Repositories (Interfaces) 
    val eventQueueRepository: EventQueueRepository by lazy {
        EventQueueRepositoryImpl(database.eventQueueDao(), gson, piiRedactor, sdkScope)
    }

    val configRepository: ConfigRepository by lazy {
        ConfigRepositoryImpl(sharedPrefs, apiService, gson)
    }

    val sessionRepository: SessionRepository by lazy {
        SessionRepositoryImpl(sharedPrefs)
    }

    val transportRepository: TransportRepository by lazy {
        TransportRepositoryImpl(apiService, jwtProvider)
    }

    val crashRepository: CrashRepository by lazy {
        CrashRepositoryImpl(eventQueueRepository, piiRedactor)
    }

    val networkRepository: NetworkRepository by lazy {
        NetworkRepositoryImpl(eventQueueRepository, piiRedactor)
    }

    val performanceRepository: PerformanceRepository by lazy {
        PerformanceRepositoryImpl(eventQueueRepository)
    }

    val interactionRepository: InteractionRepository by lazy {
        InteractionRepositoryImpl(eventQueueRepository, piiRedactor)
    }

    val pushRepository: PushRepository by lazy {
        PushRepositoryImpl(eventQueueRepository)
    }

    val customEventRepository: CustomEventRepository by lazy {
        CustomEventRepositoryImpl(eventQueueRepository, piiRedactor)
    }

    val replayRepository: ReplayRepository by lazy {
        ReplayRepositoryImpl(eventQueueRepository)
    }

    // ViewModels
    val configViewModel: ConfigViewModel by lazy {
        ConfigViewModel(configRepository, jwtProvider, appId)
    }

    val sessionViewModel: SessionViewModel by lazy {
        SessionViewModel(sessionRepository, eventQueueRepository)
    }

    val transportViewModel: TransportViewModel by lazy {
        TransportViewModel(transportRepository, eventQueueRepository, configViewModel, appContext, appId, gson)
    }

    val crashViewModel: CrashViewModel by lazy {
        CrashViewModel(crashRepository, sessionViewModel, breadcrumbBuffer)
    }

    val networkViewModel: NetworkViewModel by lazy {
        NetworkViewModel(networkRepository, sessionViewModel, breadcrumbBuffer, otelProvider)
    }

    val performanceViewModel: PerformanceViewModel by lazy {
        // Set sampling to 1.0 (100%) for debugging
        PerformanceViewModel(performanceRepository, sessionViewModel, samplingRate = 1.0)
    }

    val interactionViewModel: InteractionViewModel by lazy {
        InteractionViewModel(interactionRepository, sessionViewModel, breadcrumbBuffer)
    }

    val pushViewModel: PushViewModel by lazy {
        PushViewModel(pushRepository, sessionViewModel)
    }

    val customEventViewModel: CustomEventViewModel by lazy {
        CustomEventViewModel(customEventRepository, sessionViewModel, piiRedactor)
    }

    val replayViewModel: ReplayViewModel by lazy {
        ReplayViewModel(replayRepository, sessionViewModel)
    }

    fun init(app: Application, appId: String, credentials: MXLCredentials) {
        this.appContext = app
        this.appId = appId
        this.credentials = credentials
    }
}
