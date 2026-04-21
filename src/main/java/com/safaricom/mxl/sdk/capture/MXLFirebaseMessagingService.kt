package com.safaricom.mxl.sdk.capture

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.safaricom.mxl.sdk.di.MXLServiceLocator

class MXLFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val notificationId = message.messageId ?: return
        val campaignId = message.data["campaign_id"]

        MXLServiceLocator.pushViewModel.onReceived(notificationId, campaignId)

        // If it's a data message that we want to show a notification for,
        // we'd also call onDisplayed here if we handle the display ourselves.
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Sync token with backend if needed
    }
}
