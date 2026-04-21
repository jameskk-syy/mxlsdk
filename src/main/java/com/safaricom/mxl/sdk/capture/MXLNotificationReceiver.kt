package com.safaricom.mxl.sdk.capture

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.safaricom.mxl.sdk.di.MXLServiceLocator

class MXLNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getStringExtra("mxl_notification_id") ?: return
        val campaignId = intent.getStringExtra("mxl_campaign_id")
        
        when (intent.action) {
            "com.safaricom.mxl.NOTIFICATION_TAPPED" -> {
                MXLServiceLocator.pushViewModel.onTapped(notificationId, campaignId)
            }
            "com.safaricom.mxl.NOTIFICATION_DISMISSED" -> {
                MXLServiceLocator.pushViewModel.onDismissed(notificationId, campaignId)
            }
            "com.safaricom.mxl.NOTIFICATION_ACTION_CLICKED" -> {
                MXLServiceLocator.pushViewModel.onActionClicked(notificationId, campaignId)
            }
        }
    }
}
