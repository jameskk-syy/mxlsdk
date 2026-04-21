package com.safaricom.mxl.sdk.capture

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import com.safaricom.mxl.sdk.model.data.ViewNode
import com.safaricom.mxl.sdk.viewmodel.ReplayViewModel
import java.lang.ref.WeakReference

class ReplayHook(
    private val app: Application,
    private val viewModel: ReplayViewModel
) : Application.ActivityLifecycleCallbacks {

    private val handler = Handler(Looper.getMainLooper())
    private var currentActivityRef: WeakReference<Activity>? = null
    private val captureRunnable = object : Runnable {
        override fun run() {
            capture()
            handler.postDelayed(this, 500)
        }
    }

    fun start() {
        app.registerActivityLifecycleCallbacks(this)
        handler.post(captureRunnable)
    }

    fun stop() {
        app.unregisterActivityLifecycleCallbacks(this)
        handler.removeCallbacks(captureRunnable)
        currentActivityRef = null
    }

    private fun capture() {
        val activity = currentActivityRef?.get() ?: return
        if (!viewModel.isCapturing.value) return

        val rootView = activity.window.decorView
        val viewTree = snapshotView(rootView)
        viewModel.onViewTreeSnapshot(
            rootNode = viewTree,
            screenName = activity.javaClass.simpleName,
            screenWidth = rootView.width.toShort(),
            screenHeight = rootView.height.toShort()
        )
    }

    private fun snapshotView(view: View): ViewNode {
        val children = mutableListOf<ViewNode>()
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                children.add(snapshotView(view.getChildAt(i)))
            }
        }
        val bounds = android.graphics.Rect()
        view.getGlobalVisibleRect(bounds)
        
        return ViewNode(
            nodeId = view.id.toString(),
            className = view.javaClass.simpleName,
            resourceId = try { view.resources.getResourceEntryName(view.id) } catch (e: Exception) { null },
            bounds = bounds,
            visible = view.visibility == View.VISIBLE,
            maskedText = null, // Masking logic would go here
            children = children
        )
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivityRef = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (currentActivityRef?.get() == activity) {
            currentActivityRef = null
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
