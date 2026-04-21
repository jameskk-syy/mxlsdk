package com.safaricom.mxl.sdk.model.enums

enum class PushStage(val value: String) {
    RECEIVED("received"),
    DISPLAYED("displayed"),
    TAPPED("tapped"),
    DISMISSED("dismissed"),
    ACTION_CLICKED("action_clicked")
}
