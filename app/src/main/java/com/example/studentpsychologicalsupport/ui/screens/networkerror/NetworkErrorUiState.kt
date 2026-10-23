package com.example.studentpsychologicalsupport.ui.screens.networkerror

import com.example.studentpsychologicalsupport.domain.model.SystemStatusReport

/**
 * Trạng thái UI cho màn hình Lỗi kết nối máy chủ & Trạng thái hệ thống (Màn 7.5 networkerror).
 */
data class NetworkErrorUiState(
    val isChecking: Boolean = false,
    val report: SystemStatusReport? = null,
    val countdownSeconds: Int = 8,
    val isConnected: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
