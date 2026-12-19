package com.example.studentpsychologicalsupport.ui.screens.sossent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteRatingRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý màn hình 6.1 sossent (Yêu cầu khẩn cấp - Đã gửi).
 */
class SosSentViewModel(
    private val repository: SosRepository,
    private val currentUserRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val enablePolling: Boolean = repository is RemoteSosRepository,
    private val supportRepository: SupportRepository = RemoteSupportRepository(),
    private val ratingRepository: RemoteRatingRepository = RemoteRatingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SosSentUiState())
    val uiState: StateFlow<SosSentUiState> = _uiState.asStateFlow()

    init {
        loadSosEvent()
        if (enablePolling) {
            startPollingActiveSos()
        }
    }

    fun refreshSilently() {
        val remoteRepo = repository as? RemoteSosRepository ?: return
        viewModelScope.launch(dispatcher) {
            val result = remoteRepo.checkActiveSos()
            result.onSuccess { activeEvent ->
                if (activeEvent == null) {
                    val becameClosed = !_uiState.value.isClosedByCounselor
                    _uiState.update { state ->
                        if (state.isClosedByCounselor) state
                        else state.copy(
                            isClosedByCounselor = true,
                            userMessage = "Sự kiện SOS đã được chuyên viên kết thúc."
                        )
                    }
                    if (becameClosed) loadClosedSosRatingState()
                } else {
                    _uiState.update { state ->
                        state.copy(
                            event = activeEvent,
                            isCancelled = state.isCancelled || activeEvent.isCancelled,
                            isClosedByCounselor = false
                        )
                    }
                }
            }
        }
    }

    private fun startPollingActiveSos() {
        val remoteRepo = repository as? RemoteSosRepository ?: return
        viewModelScope.launch(dispatcher) {
            while (isActive) {
                delay(4000L)
                val result = remoteRepo.checkActiveSos()
                result.onSuccess { activeEvent ->
                    if (activeEvent == null) {
                        val becameClosed = !_uiState.value.isClosedByCounselor
                        _uiState.update { state ->
                            if (state.isClosedByCounselor) {
                                state
                            } else {
                                state.copy(
                                    isClosedByCounselor = true,
                                    userMessage = "Sự kiện SOS đã được chuyên viên kết thúc."
                                )
                            }
                        }
                        if (becameClosed) loadClosedSosRatingState()
                        return@launch
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                event = activeEvent,
                                isCancelled = state.isCancelled || activeEvent.isCancelled,
                                isClosedByCounselor = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun loadSosEvent(eventId: String = "CURRENT_SOS") {
        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getSosEvent(eventId = eventId, role = currentUserRole)
            result.onSuccess { event ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        event = event,
                        supplementaryNoteInput = event.supplementaryNote ?: "",
                        isCancelled = event.isCancelled
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Không thể tải thông tin SOS."
                    )
                }
            }
        }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(supplementaryNoteInput = note) }
    }

    fun submitSupplementaryNote() {
        val eventId = _uiState.value.event?.id ?: return
        val note = _uiState.value.supplementaryNoteInput.trim()
        if (note.isEmpty()) return

        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isNoteSubmitting = true, errorMessage = null) }
            val result = repository.sendSupplementaryNote(
                eventId = eventId,
                note = note,
                role = currentUserRole
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isNoteSubmitting = false,
                        isNoteSaved = true,
                        userMessage = "Đã lưu ghi chú bổ sung."
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isNoteSubmitting = false,
                        errorMessage = throwable.message ?: "Không thể gửi ghi chú."
                    )
                }
            }
        }
    }

    fun onShowCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = true) }
    }

    fun onDismissCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = false) }
    }

    fun confirmCancelMisclick(onCancelledSuccess: () -> Unit = {}) {
        val eventId = _uiState.value.event?.id ?: return

        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isLoading = true, showCancelDialog = false, errorMessage = null) }
            val result = repository.cancelSosMisclick(eventId = eventId, role = currentUserRole)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isCancelled = true,
                        userMessage = "Đã ghi nhận bạn báo bấm nhầm. Chuyên viên sẽ kiểm tra và hoàn tất đóng sự kiện."
                    )
                }
                onCancelledSuccess()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Không thể hủy yêu cầu khẩn cấp."
                    )
                }
            }
        }
    }

    private fun loadClosedSosRatingState() {
        val targetEventId = _uiState.value.event?.id
        viewModelScope.launch(dispatcher) {
            val matched = if (!targetEventId.isNullOrBlank()) {
                supportRepository.getSupportRequests().getOrNull()?.firstOrNull { it.id == targetEventId }
            } else null
            _uiState.update { state ->
                if (matched != null) {
                    state.copy(
                        canRate = matched.canRate,
                        myRatingStars = matched.myRatingStars,
                        isFalseSos = matched.isFalseSos || state.isCancelled
                    )
                } else {
                    state.copy(
                        canRate = !state.isCancelled,
                        isFalseSos = state.isCancelled
                    )
                }
            }
        }
    }

    fun onShowRatingDialog() {
        _uiState.update { it.copy(showRatingDialog = true, ratingError = null) }
    }

    fun onDismissRatingDialog() {
        if (_uiState.value.isSubmittingRating) return
        _uiState.update { it.copy(showRatingDialog = false, ratingError = null) }
    }

    fun submitSosRating(stars: Int, comment: String?) {
        val targetId = _uiState.value.event?.id?.toIntOrNull() ?: return
        if (_uiState.value.isSubmittingRating) return
        _uiState.update { it.copy(isSubmittingRating = true, ratingError = null) }
        viewModelScope.launch(dispatcher) {
            ratingRepository.submitRating("SOS", targetId, stars, comment)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingRating = false,
                            showRatingDialog = false,
                            ratingError = null,
                            canRate = false,
                            myRatingStars = stars,
                            userMessage = "Cảm ơn bạn đã đánh giá chuyên viên hỗ trợ ($stars/5 sao)."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingRating = false,
                            ratingError = err.message ?: "Không thể gửi đánh giá."
                        )
                    }
                }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
