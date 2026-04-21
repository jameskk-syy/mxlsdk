package com.safaricom.mxl.sdk.model.data

import android.graphics.Rect

data class SessionReplayEventData(
    val replayId: String,
    val sequenceNumber: Int,
    val screenName: String,
    val screenWidth: Short,
    val screenHeight: Short,
    val frames: List<ReplayFrame>,
    val appVersion: String,
    val deviceModel: String,
    val osVersion: String
)

data class ReplayFrame(
    val frameId: String,
    val timestampMs: Long,
    val frameType: String,      // full_snapshot | incremental_mutation
    val viewTree: ViewNode? = null,
    val mutations: List<ViewMutation> = emptyList()
)

data class ViewNode(
    val nodeId: String,
    val className: String,
    val resourceId: String? = null,
    val bounds: Rect,
    val visible: Boolean,
    val maskedText: String? = null,
    val children: List<ViewNode> = emptyList()
)

data class ViewMutation(
    val nodeId: String,
    val mutationType: String,    // add | remove | update | move
    val oldValue: Any? = null,
    val newValue: Any? = null
)
