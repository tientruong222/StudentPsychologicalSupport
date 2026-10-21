package com.example.studentpsychologicalsupport.ui.screens.home

import androidx.lifecycle.ViewModel
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.ui.components.NavTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel quản lý logic và trạng thái của màn hình Trang chủ.
 * Cung cấp dữ liệu mẫu (fake-first) theo ARCHITECTURE.md mục 4.
 */
class HomeViewModel : ViewModel() {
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

    fun onTabSelected(tab: NavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onSosTriggered() {
        _uiState.update { it.copy(isSosActive = true) }
    }
}
