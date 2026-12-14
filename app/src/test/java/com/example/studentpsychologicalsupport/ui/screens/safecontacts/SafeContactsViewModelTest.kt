package com.example.studentpsychologicalsupport.ui.screens.safecontacts

import com.example.studentpsychologicalsupport.data.fake.FakeSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.SafeContact
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeContactsViewModelTest {

    @Test
    fun loadContacts_asStudent_success_populatesContacts() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = SafeContactsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAccessDenied)
        assertNull(state.errorMessage)
        assertEquals(2, state.contacts.size)
        assertTrue(state.primaryContact?.isVerified == true)
        assertFalse(state.canAddMore)
    }

    @Test
    fun loadContacts_asContact_accessDenied() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = SafeContactsViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun toggleSosPermission_updatesState() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = SafeContactsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.toggleSosPermission("sc-01", false)

        val updated = viewModel.uiState.value.contacts.find { it.id == "sc-01" }
        assertNotNull(updated)
        assertFalse(updated!!.allowSosAlert)
    }

    @Test
    fun resendInvite_setsUserMessage() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = SafeContactsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.resendInvite("sc-02")
        assertEquals("Đã gửi lại lời mời thành công.", viewModel.uiState.value.userMessage)

        viewModel.dismissUserMessage()
        assertNull(viewModel.uiState.value.userMessage)
    }

    @Test
    fun loadContacts_error_setsErrorMessage() = runBlocking {
        val repo = FakeSafeContactRepository(shouldReturnError = true)
        val viewModel = SafeContactsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun onScreenResumed_skipsInitialResumeThenReloadsFreshContacts() = runBlocking {
        val backing = mutableListOf<SafeContact>()
        var fetchCount = 0
        val delegate = FakeSafeContactRepository()
        val repo = object : SafeContactRepository by delegate {
            override suspend fun getSafeContacts(role: UserRole): Result<List<SafeContact>> {
                fetchCount++
                return Result.success(backing.toList())
            }
        }

        val viewModel = SafeContactsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        assertEquals(1, fetchCount)
        assertTrue(viewModel.uiState.value.contacts.isEmpty())

        // Lần ON_RESUME đầu tiên ngay sau khi vào màn hình không gọi lặp API
        viewModel.onScreenResumed()
        assertEquals(1, fetchCount)

        // Sau khi quay lại từ AddContactScreen, onScreenResumed() phải tải lại danh sách mới
        backing.add(
            SafeContact(
                id = "sc-new",
                name = "Nguyen Thi Lan",
                relationship = "Mẹ",
                maskedPhone = "09••••• 160",
                isPrimary = true,
                isVerified = true,
                allowSosAlert = true
            )
        )
        viewModel.onScreenResumed()

        assertEquals(2, fetchCount)
        val updated = viewModel.uiState.value
        assertFalse(updated.isLoading)
        assertNull(updated.errorMessage)
        assertEquals(1, updated.contacts.size)
        assertEquals("sc-new", updated.contacts.first().id)
        assertTrue(updated.contacts.first().isVerified)
    }
}
