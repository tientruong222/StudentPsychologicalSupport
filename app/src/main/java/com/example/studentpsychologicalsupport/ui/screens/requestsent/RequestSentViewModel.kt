package com.example.studentpsychologicalsupport.ui.screens.requestsent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteRatingRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository
import com.example.studentpsychologicalsupport.domain.model.SupportRequest
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý dữ liệu và trạng thái màn hình Yêu cầu đã gửi (Screen 3.4).
 */
class RequestSentViewModel(
    private val repository: SupportRepository = RemoteSupportRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val ratingRepository: RemoteRatingRepository = RemoteRatingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestSentUiState(isLoading = true))
    val uiState: StateFlow<RequestSentUiState> = _uiState.asStateFlow()

    private var skipNextResumeRefresh: Boolean = true

    init {
        loadRequests()
    }

    fun onScreenResumed() {
        if (skipNextResumeRefresh) {
            skipNextResumeRefresh = false
            return
        }
        loadRequests(showLoading = false)
    }

    fun retry() = loadRequests(showLoading = true)

    fun loadRequests(showLoading: Boolean = true) {
        if (showLoading) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        }
        viewModelScope.launch(dispatcher) {
            val result = repository.getSupportRequests()
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        requests = result.getOrDefault(emptyList())
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải danh sách yêu cầu đã gửi."
                    )
                }
            }
        }
    }

    fun onRateClicked(request: SupportRequest) {
        _uiState.update {
            it.copy(requestToRate = request, ratingError = null, ratingSuccessMessage = null)
        }
    }

    fun dismissRatingDialog() {
        if (_uiState.value.isSubmittingRating) return
        _uiState.update { it.copy(requestToRate = null, ratingError = null) }
    }

    fun submitRating(stars: Int, comment: String?) {
        val req = _uiState.value.requestToRate ?: return
        val targetId = req.id.toIntOrNull() ?: return
        if (_uiState.value.isSubmittingRating) return
        val targetType = if (req.source.equals("STUDENT_SOS", ignoreCase = true)) "SOS" else "SUPPORT_REQUEST"

        _uiState.update { it.copy(isSubmittingRating = true, ratingError = null) }
        viewModelScope.launch(dispatcher) {
            ratingRepository.submitRating(targetType, targetId, stars, comment)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingRating = false,
                            requestToRate = null,
                            ratingError = null,
                            ratingSuccessMessage = "Cảm ơn bạn đã gửi đánh giá ($stars/5 sao)."
                        )
                    }
                    loadRequests(showLoading = false)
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

    fun clearRatingMessage() {
        _uiState.update { it.copy(ratingSuccessMessage = null) }
    }
}
