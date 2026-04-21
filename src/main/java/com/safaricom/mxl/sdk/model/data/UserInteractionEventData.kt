package com.safaricom.mxl.sdk.model.data

data class UserInteractionEventData(
    val eventId: String,
    val interactionType: String, // screen_view | tap | swipe | scroll | long_press
    val screenName: String,
    val targetId: String? = null,
    val xCoordinate: Float? = null,
    val yCoordinate: Float? = null,
    val dwellTimeMs: Int? = null,
    val previousScreen: String? = null,
    val appVersion: String,
    val deviceModel: String,
    val osVersion: String
)
