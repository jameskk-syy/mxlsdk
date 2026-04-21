package com.safaricom.mxl.sdk.capture

import com.safaricom.mxl.sdk.viewmodel.CrashViewModel

class CrashCaptureHook(
    private val viewModel: CrashViewModel
) {
    fun install()   = viewModel.install()
    fun uninstall() = viewModel.uninstall()
}
