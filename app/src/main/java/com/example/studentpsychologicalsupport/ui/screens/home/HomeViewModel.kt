package com.example.studentpsychologicalsupport.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.domain.model.SosEvent
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import com.example.studentpsychologicalsupport.ui.components.NavTab
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic và trạng thái của màn hình Trang chủ.
 * Cung cấp cơ chế Debounce 5 giây chống kích hoạt lặp SOS khi đang gửi hoặc sau khi gửi thành công.
 */
class HomeViewModel(
    private val sosRepository: SosRepository? = null,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            studentName = "bạn",
            upcomingAppointment = Appointment(
                id = "apt-default-1",
                dayOfWeek = "TH 5",
                dayOfMonth = "08",
                title = "Tham vấn trực tiếp",
                time = "09:00",
                locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                status = AppointmentStatus.CONFIRMED
            ),
            selectedTab = NavTab.HOME,
            hasUnreadNotifications = true
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var isSending: Boolean = false
    private var lastSuccessTimestamp: Long = 0L

    fun onTabSelected(tab: NavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    /**
     * Kích hoạt phát tín hiệu SOS khi người dùng nhấn giữ trọn vẹn 3 giây.
     * Quy tắc Debounce 5s:
     * - Khi đang gửi: Chặn mọi lần bấm tiếp theo.
     * - Sau khi gửi thành công: Chặn gửi mới trong vòng 5 giây.
     * - Sau khi thất bại: KHÔNG áp dụng debounce, cho phép người dùng bấm lại ngay.
     */
    fun onSosTriggered(
        onSuccess: (SosEvent) -> Unit = {},
        onFailure: (Throwable) -> Unit = {}
    ) {
        val now = System.currentTimeMillis()
        if (isSending) return
        if (lastSuccessTimestamp > 0 && now - lastSuccessTimestamp < 5000L) {
            return
        }

        isSending = true
        _uiState.update { it.copy(isSosSending = true, isSosActive = true) }

        viewModelScope.launch(dispatcher) {
            val repo = sosRepository
            if (repo == null) {
                isSending = false
                _uiState.update { it.copy(isSosSending = false) }
                onFailure(IllegalStateException("SosRepository chưa được cung cấp."))
                return@launch
            }

            val result = repo.triggerSos(UserRole.STUDENT)
            isSending = false
            _uiState.update { it.copy(isSosSending = false) }

            result.onSuccess { event ->
                lastSuccessTimestamp = System.currentTimeMillis()
                onSuccess(event)
            }.onFailure { throwable ->
                // Khi thất bại: reset ngay để cho phép thử lại lập tức
                lastSuccessTimestamp = 0L
                onFailure(throwable)
            }
        }
    }
}
