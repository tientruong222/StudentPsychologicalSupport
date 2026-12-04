package com.example.studentpsychologicalsupport.ui.screens.profile

import com.example.studentpsychologicalsupport.data.fake.FakeStudentProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileViewModelTest {

    @Test
    fun loadProfileData_success_populatesUiState() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = false)
        val viewModel = ProfileViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("ThS. Trần Thị Mai", state.counselorName)
        assertEquals("15/10/2026", state.assignedDate)
        assertEquals("Đang hỗ trợ", state.status)
        assertEquals(2, state.guidances.size)
        assertEquals("BUỔI 18/10/2026", state.guidances[0].sessionTitle)
    }

    @Test
    fun loadProfileData_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = true)
        val viewModel = ProfileViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Lỗi mô phỏng"))
    }

    @Test
    fun retry_reloadsDataSuccessfully() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = true)
        val viewModel = ProfileViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        // Initially in error state
        assertNotNull(viewModel.uiState.value.errorMessage)

        // Switch repository to success and retry
        fakeRepo.shouldReturnError = false
        viewModel.retry()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("ThS. Trần Thị Mai", state.counselorName)
    }

    @Test
    fun onScreenResumed_skipsFirstCallThenRefreshesOnSubsequentResumes() = runBlocking {
        var fetchCount = 0
        val countingRepo = object : com.example.studentpsychologicalsupport.domain.repository.StudentProfileRepository {
            override suspend fun getStudentProfile(): Result<com.example.studentpsychologicalsupport.domain.model.StudentProfile> {
                fetchCount++
                return Result.success(
                    com.example.studentpsychologicalsupport.domain.model.StudentProfile(
                        id = "1",
                        fullName = "SV",
                        studentCode = "21522648",
                        faculty = "KTPM",
                        className = "SE",
                        email = "a@gm.uit.edu.vn",
                        phoneNumber = "0900000000",
                        counselorName = "ThS. Tâm",
                        assignedDate = "01/12/2026",
                        status = if (fetchCount > 1) "Đã hoàn thành" else "Đang hỗ trợ"
                    )
                )
            }

            override suspend fun getCounselorGuidances(): Result<List<com.example.studentpsychologicalsupport.domain.model.CounselorGuidance>> {
                return Result.success(
                    listOf(
                        com.example.studentpsychologicalsupport.domain.model.CounselorGuidance(
                            id = "gd-1",
                            sessionTitle = "BUỔI 01/12/2026",
                            isShared = true,
                            adviceText = "Thư giãn"
                        )
                    )
                )
            }

            override suspend fun logout(): Result<Unit> = Result.success(Unit)
        }

        val viewModel = ProfileViewModel(repository = countingRepo, dispatcher = Dispatchers.Unconfined)
        assertEquals(1, fetchCount)
        assertEquals("Đang hỗ trợ", viewModel.uiState.value.status)

        // Lần ON_RESUME đầu tiên ngay lúc vào màn bị bỏ qua
        viewModel.onScreenResumed()
        assertEquals(1, fetchCount)

        // Lần ON_RESUME tiếp theo tải lại và giữ nguyên hướng dẫn khi đã hoàn thành
        viewModel.onScreenResumed()
        assertEquals(2, fetchCount)
        assertEquals("Đã hoàn thành", viewModel.uiState.value.status)
        assertEquals(1, viewModel.uiState.value.guidances.size)

        // Gọi refresh() chủ động
        viewModel.refresh()
        assertEquals(3, fetchCount)
    }
}
