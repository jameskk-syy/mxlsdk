package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.model.enums.PushStage
import com.safaricom.mxl.sdk.repository.PushRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PushViewModel(
    private val pushRepository: PushRepository,
    private val sessionViewModel: SessionViewModel
) : ViewModel() {

    private val _funnelState = MutableStateFlow<Map<String, PushStage>>(emptyMap())
    val funnelState: StateFlow<Map<String, PushStage>> = _funnelState.asStateFlow()

    fun onReceived(notificationId: String, campaignId: String?) {
        advance(notificationId, campaignId, PushStage.RECEIVED)
    }

    fun onDisplayed(notificationId: String, campaignId: String?) {
        advance(notificationId, campaignId, PushStage.DISPLAYED)
    }

    fun onTapped(notificationId: String, campaignId: String?) {
        advance(notificationId, campaignId, PushStage.TAPPED)
    }

    fun onDismissed(notificationId: String, campaignId: String?) {
        advance(notificationId, campaignId, PushStage.DISMISSED)
    }

    fun onActionClicked(notificationId: String, campaignId: String?) {
        advance(notificationId, campaignId, PushStage.ACTION_CLICKED)
    }

    private fun advance(notifId: String, campaignId: String?, stage: PushStage) {
        _funnelState.value += (notifId to stage)
        pushRepository.record(
            stage          = stage,
            notificationId = notifId,
            campaignId     = campaignId,
            sessionId      = sessionViewModel.currentSessionId()
        )
        sessionViewModel.onEventRecorded()
    }
}
