package com.safaricom.mxl.sdk.model.data

data class PushNotificationEventData(
    val notificationId: String,
    val messageId: String? = null,
    val eventStage: String,  // received | displayed | tapped | dismissed | action_clicked
    val campaignId: String? = null,
    val deliveryLatencyMs: Int? = null,
    val appVersion: String,
    val deviceModel: String,
    val osVersion: String
)
