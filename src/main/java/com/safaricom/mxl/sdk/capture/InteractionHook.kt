package com.safaricom.mxl.sdk.capture

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.core.view.GestureDetectorCompat
import com.safaricom.mxl.sdk.viewmodel.InteractionViewModel

class InteractionHook(
    private val app: Application,
    private val viewModel: InteractionViewModel
) : Application.ActivityLifecycleCallbacks {

    fun install()   = app.registerActivityLifecycleCallbacks(this)
    fun uninstall() = app.unregisterActivityLifecycleCallbacks(this)

    override fun onActivityResumed(activity: Activity) {
        viewModel.onScreenView(activity.javaClass.simpleName)
        attachGestureDetector(activity)
    }

    private fun attachGestureDetector(activity: Activity) {
        val detector = GestureDetectorCompat(activity, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                viewModel.onTap(e.rawX, e.rawY, null); return false
            }
            override fun onLongPress(e: MotionEvent) {
                viewModel.onLongPress(e.rawX, e.rawY)
            }
            override fun onFling(e1: MotionEvent?, e2: MotionEvent,
                                  vx: Float, vy: Float): Boolean {
                e1?.let { viewModel.onSwipe(it.rawX, it.rawY) }; return false
            }
        })
        activity.window.decorView.setOnTouchListener { _, event ->
            detector.onTouchEvent(event); false
        }
    }

    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
