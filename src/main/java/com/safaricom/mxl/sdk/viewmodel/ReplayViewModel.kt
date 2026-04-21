package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.model.data.ReplayFrame
import com.safaricom.mxl.sdk.model.data.ViewMutation
import com.safaricom.mxl.sdk.model.data.ViewNode
import com.safaricom.mxl.sdk.repository.ReplayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*

class ReplayViewModel(
    private val replayRepository: ReplayRepository,
    private val sessionViewModel: SessionViewModel,
    private val samplingRate: Double = 0.01
) : ViewModel() {

    private val _isCapturing = MutableStateFlow(false)
    val isCapturing: StateFlow<Boolean> = _isCapturing.asStateFlow()

    private var lastSnapshot: ViewNode? = null
    private var sequenceNumber = 0

    // Only capture for 1% of sessions
    fun shouldCaptureThisSession() = Math.random() < samplingRate

    // Called by ReplayHook every 500ms with the current view tree
    fun onViewTreeSnapshot(
        rootNode: ViewNode,
        screenName: String,
        screenWidth: Short,
        screenHeight: Short
    ) {
        if (!_isCapturing.value) return

        val frame = if (lastSnapshot == null) {
            ReplayFrame(
                frameId     = UUID.randomUUID().toString(),
                timestampMs = System.currentTimeMillis(),
                frameType   = "full_snapshot",
                viewTree    = rootNode
            )
        } else {
            val mutations = computeMutations(lastSnapshot!!, rootNode)
            if (mutations.isEmpty()) return
            ReplayFrame(
                frameId     = UUID.randomUUID().toString(),
                timestampMs = System.currentTimeMillis(),
                frameType   = "incremental_mutation",
                mutations   = mutations
            )
        }
        lastSnapshot = rootNode

        replayRepository.record(
            sessionId      = sessionViewModel.currentSessionId(),
            sequenceNumber = ++sequenceNumber,
            screenName     = screenName,
            screenWidth    = screenWidth,
            screenHeight   = screenHeight,
            frame          = frame
        )
    }

    fun startCapture() { _isCapturing.value = true }
    fun stopCapture()  {
        _isCapturing.value = false
        lastSnapshot = null
        sequenceNumber = 0
    }

    private fun computeMutations(old: ViewNode, new: ViewNode): List<ViewMutation> {
        val mutations = mutableListOf<ViewMutation>()
        if (old.bounds != new.bounds || old.visible != new.visible || old.maskedText != new.maskedText) {
            mutations += ViewMutation(new.nodeId, "update", old, new)
        }
        val minSize = minOf(old.children.size, new.children.size)
        for (i in 0 until minSize) {
            mutations += computeMutations(old.children[i], new.children[i])
        }
        return mutations
    }
}
