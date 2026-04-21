package com.safaricom.mxl.sdk.capture

import com.safaricom.mxl.sdk.viewmodel.PushViewModel

object MXLPushTracker {
    private var viewModel: PushViewModel? = null

    fun init(pushViewModel: PushViewModel) {
        viewModel = pushViewModel
    }

    fun stop() {
        viewModel = null
    }

    // This can be called by host app to manually track push events if they don't use our service
    fun trackReceived(notificationId: String, campaignId: String?) {
        viewModel?.onReceived(notificationId, campaignId)
    }

    fun trackDisplayed(notificationId: String, campaignId: String?) {
        viewModel?.onDisplayed(notificationId, campaignId)
    }

    fun trackTapped(notificationId: String, campaignId: String?) {
        viewModel?.onTapped(notificationId, campaignId)
    }
}
