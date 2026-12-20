package com.example.studentpsychologicalsupport.ui.screens.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository
import com.example.studentpsychologicalsupport.domain.model.SlotTakenException
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý dữ liệu và thao tác đặt lịch tham vấn (Screen 3.2).
 */
class BookingViewModel(
    private val repository: SupportRepository = RemoteSupportRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState(isLoading = true))
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    init {
        loadBookingData()
    }

    fun loadBookingData() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val counselorsResult = repository.getAvailableCounselors()
            if (counselorsResult.isFailure) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Không thể tải thông tin đặt lịch.")
                }
                return@launch
            }

            val counselors = counselorsResult.getOrDefault(emptyList())
            if (counselors.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        counselors = emptyList(),
                        selectedCounselorId = null,
                        days = emptyList(),
                        selectedDate = null,
                        slots = emptyList(),
                        selectedSlot = null
                    )
                }
                return@launch
            }
            val defaultCounselorId = counselors.first().id
            val daysResult = repository.getAvailableDays(defaultCounselorId)
            if (daysResult.isFailure) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Không thể tải thông tin đặt lịch.")
                }
                return@launch
            }

            val days = daysResult.getOrDefault(emptyList())
            val defaultDate = days.getOrNull(1)?.fullDateString ?: days.firstOrNull()?.fullDateString

            val slotsResult = if (defaultDate != null) {
                repository.getTimeSlots(defaultCounselorId, defaultDate)
            } else {
                Result.success(emptyList())
            }

            val slots = slotsResult.getOrDefault(emptyList())
            val defaultSlot = slots.firstOrNull { it.isAvailable }?.time

            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = null,
                    counselors = counselors,
                    selectedCounselorId = defaultCounselorId,
                    days = days,
                    selectedDate = defaultDate,
                    slots = slots,
                    selectedSlot = defaultSlot
                )
            }
        }
    }

    fun selectCounselor(counselorId: String) {
        _uiState.update { it.copy(selectedCounselorId = counselorId) }
        viewModelScope.launch(dispatcher) {
            val currentDate = _uiState.value.selectedDate
            val daysResult = repository.getAvailableDays(counselorId)
            val updatedDays = if (daysResult.isSuccess) {
                daysResult.getOrDefault(emptyList())
            } else {
                _uiState.value.days
            }
            val targetDate = if (updatedDays.any { it.fullDateString == currentDate }) {
                currentDate
            } else {
                updatedDays.firstOrNull()?.fullDateString
            }

            val slots = if (targetDate != null) {
                repository.getTimeSlots(counselorId, targetDate).getOrNull()
            } else {
                emptyList()
            }

            _uiState.update {
                val finalSlots = slots ?: it.slots
                it.copy(
                    days = updatedDays,
                    selectedDate = targetDate,
                    slots = finalSlots,
                    selectedSlot = if (finalSlots.any { s -> s.time == it.selectedSlot && s.isAvailable }) {
                        it.selectedSlot
                    } else {
                        finalSlots.firstOrNull { s -> s.isAvailable }?.time
                    }
                )
            }
        }
    }

    fun selectDate(dateString: String) {
        _uiState.update { it.copy(selectedDate = dateString) }
        refreshSlots()
    }

    fun selectSlot(slot: String) {
        _uiState.update { it.copy(selectedSlot = slot) }
    }

    fun onReasonChanged(reason: String) {
        _uiState.update { it.copy(reason = reason) }
    }

    private fun refreshSlots() {
        val counselorId = _uiState.value.selectedCounselorId ?: return
        val date = _uiState.value.selectedDate ?: return
        viewModelScope.launch(dispatcher) {
            val result = repository.getTimeSlots(counselorId, date)
            if (result.isSuccess) {
                val slots = result.getOrDefault(emptyList())
                _uiState.update {
                    it.copy(
                        slots = slots,
                        selectedSlot = if (slots.any { s -> s.time == it.selectedSlot && s.isAvailable }) {
                            it.selectedSlot
                        } else {
                            slots.firstOrNull { s -> s.isAvailable }?.time
                        }
                    )
                }
            }
        }
    }

    fun submitBooking() {
        val state = _uiState.value
        val slot = state.slots.firstOrNull { it.time == state.selectedSlot && it.isAvailable } ?: return
        val availabilityId = slot.availabilityId ?: return

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val res = repository.bookAppointment(availabilityId = availabilityId, reason = state.reason)
            val error = res.exceptionOrNull()
            if (error == null) {
                _uiState.update { it.copy(isSubmitting = false, isBookingSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = error.message ?: "Đặt lịch không thành công.")
                }
                // Suất vừa bị người khác đặt: tải lại để bỏ suất đó khỏi danh sách.
                if (error is SlotTakenException) refreshSlots()
            }
        }
    }

    fun retry() {
        loadBookingData()
    }
}
