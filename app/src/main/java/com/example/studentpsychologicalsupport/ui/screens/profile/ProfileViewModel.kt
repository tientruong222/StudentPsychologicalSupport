package com.example.studentpsychologicalsupport.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteStudentProfileRepository
import com.example.studentpsychologicalsupport.domain.repository.StudentProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý dữ liệu và trạng thái màn hình Hồ sơ (Screen 2.2).
 */
class ProfileViewModel(
    private val repository: StudentProfileRepository = RemoteStudentProfileRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var skipNextResumeRefresh: Boolean = true

    init {
        loadProfileData(showLoading = true)
    }

    fun onScreenResumed() {
        if (skipNextResumeRefresh) {
            skipNextResumeRefresh = false
            return
        }
        loadProfileData(showLoading = false)
    }

    fun refresh() {
        loadProfileData(showLoading = false)
    }

    fun loadProfileData(showLoading: Boolean = true) {
        if (showLoading) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        }
        viewModelScope.launch(dispatcher) {
            val profileResult = repository.getStudentProfile()
            val guidancesResult = repository.getCounselorGuidances()

            if (profileResult.isSuccess && guidancesResult.isSuccess) {
                val profile = profileResult.getOrNull()
                val guidances = guidancesResult.getOrDefault(emptyList())

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        counselorName = profile?.counselorName,
                        counselorAvatarUrl = profile?.counselorAvatarUrl,
                        assignedDate = profile?.assignedDate,
                        status = profile?.status ?: "Chưa có hồ sơ",
                        guidances = guidances
                    )
                }
            } else {
                val err = profileResult.exceptionOrNull()?.message
                    ?: guidancesResult.exceptionOrNull()?.message
                    ?: "Không thể tải dữ liệu hồ sơ."
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err
                    )
                }
            }
        }
    }

    fun retry() {
        loadProfileData(showLoading = true)
    }
}
