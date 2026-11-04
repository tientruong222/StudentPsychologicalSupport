package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import com.example.studentpsychologicalsupport.domain.model.ConsentScopes

/**
 * UI State màn Quyền sử dụng dữ liệu: 4 phạm vi chấp thuận theo FR-03.
 * Backend chỉ kích hoạt tài khoản khi đồng ý đủ cả 4, nên nút tiếp tục chỉ bật khi đã chọn hết.
 */
data class DataPrivacyUiState(
    val grantedScopes: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    val isConfirmEnabled: Boolean
        get() = grantedScopes.containsAll(ConsentScopes.ALL) && !isLoading
}
