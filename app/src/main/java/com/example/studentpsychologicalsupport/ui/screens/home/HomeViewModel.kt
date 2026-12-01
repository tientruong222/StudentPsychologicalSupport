package com.example.studentpsychologicalsupport.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository
import com.example.studentpsychologicalsupport.domain.model.SosEvent
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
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
 * - Kiểm tra trạng thái SOS đang hoạt động khi khởi tạo (GET /api/v1/sos/active).
 * - Tải lịch hẹn sắp tới gần nhất từ [SupportRepository].
 * - Cung cấp cơ chế Debounce 5 giây chống kích hoạt lặp SOS khi đang gửi hoặc sau khi gửi thành công.
 * - Cho phép sinh viên chủ động hủy/đóng sự kiện SOS khi đã an toàn.
 */
class HomeViewModel(
    private val sosRepository: SosRepository? = null,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val supportRepository: SupportRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            studentName = "bạn",
            upcomingAppointment = null,
            selectedTab = NavTab.HOME,
            hasUnreadNotifications = false
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var isSending: Boolean = false
    private var lastSuccessTimestamp: Long = 0L
    private var skipNextResumeRefresh: Boolean = true

    init {
        refreshActiveSos()
        refreshUpcomingAppointment()
    }

    fun onScreenResumed() {
        if (skipNextResumeRefresh) {
            skipNextResumeRefresh = false
            return
        }
        refreshUpcomingAppointment()
        refreshActiveSos()
    }

    fun onTabSelected(tab: NavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    /**
     * Tải lịch hẹn sắp tới gần nhất từ server để hiển thị trên Trang chủ.
     */
    fun refreshUpcomingAppointment() {
        val repo = supportRepository ?: return
        viewModelScope.launch(dispatcher) {
            repo.getUpcomingAppointments().onSuccess { appointments ->
                _uiState.update {
                    it.copy(upcomingAppointment = appointments.firstOrNull())
                }
            }
        }
    }

    /**
     * Tải và kiểm tra trạng thái SOS đang hoạt động từ server.
     */
    fun refreshActiveSos() {
        val repo = sosRepository ?: return
        viewModelScope.launch(dispatcher) {
            val result = if (repo is RemoteSosRepository) {
                repo.checkActiveSos()
            } else {
                repo.getSosEvent("CURRENT_SOS", UserRole.STUDENT).getOrNull()?.let { Result.success(it) } ?: Result.success(null)
            }

            result.onSuccess { activeEvent ->
                _uiState.update {
                    it.copy(
                        isSosActive = activeEvent != null && !activeEvent.isCancelled,
                        activeSosEvent = activeEvent
                    )
                }
            }
        }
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
        _uiState.update { it.copy(isSosSending = true) }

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
                _uiState.update {
                    it.copy(
                        isSosActive = true,
                        activeSosEvent = event
                    )
                }
                onSuccess(event)
            }.onFailure { throwable ->
                // Khi thất bại: reset ngay để cho phép thử lại lập tức
                lastSuccessTimestamp = 0L
                onFailure(throwable)
            }
        }
    }

    /**
     * Sinh viên hủy/đóng sự kiện SOS khi đã an toàn hoặc bấm nhầm.
     */
    fun onCancelActiveSos(
        onSuccess: () -> Unit = {},
        onFailure: (Throwable) -> Unit = {}
    ) {
        val repo = sosRepository ?: return
        val currentEvent = _uiState.value.activeSosEvent
        val eventId = currentEvent?.id ?: "CURRENT_SOS"

        viewModelScope.launch(dispatcher) {
            val result = repo.cancelSosMisclick(eventId, UserRole.STUDENT)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSosActive = false,
                        activeSosEvent = null
                    )
                }
                onSuccess()
            }.onFailure { throwable ->
                onFailure(throwable)
            }
        }
    }
}
