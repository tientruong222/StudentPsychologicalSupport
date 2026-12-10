package com.example.studentpsychologicalsupport.ui.screens.addcontact

import com.example.studentpsychologicalsupport.data.fake.FakeSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddContactViewModelTest {

    @Test
    fun initialState_isFormValidFalse() {
        val repo = FakeSafeContactRepository()
        val viewModel = AddContactViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isFormValid)
        assertFalse(state.isSuccess)
        assertFalse(state.isAccessDenied)
    }

    @Test
    fun noPrimaryContactYet_defaultsToPrimary() {
        val viewModel = AddContactViewModel(
            repository = FakeSafeContactRepository(returnEmptyContacts = true),
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )
        assertTrue(viewModel.uiState.value.isPrimary)
    }

    @Test
    fun existingPrimaryContact_defaultsToBackup() {
        val repo = FakeSafeContactRepository()
        val hasPrimary = runBlocking { repo.getSafeContacts(UserRole.STUDENT).getOrThrow().any { it.isPrimary } }
        val viewModel = AddContactViewModel(repository = repo, userRole = UserRole.STUDENT, dispatcher = Dispatchers.Unconfined)
        assertEquals(!hasPrimary, viewModel.uiState.value.isPrimary)
    }

    @Test
    fun inputValidDetails_enablesForm() {
        val repo = FakeSafeContactRepository()
        val viewModel = AddContactViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNameChange("Trần Thị Hoa")
        viewModel.onPhoneChange("0987654321")
        viewModel.onRelationshipChange("Mẹ")
        viewModel.onPriorityChange(true)
        viewModel.onAllowSosChange(true)

        val state = viewModel.uiState.value
        assertTrue(state.isFormValid)
        assertEquals("Trần Thị Hoa", state.name)
        assertEquals("0987654321", state.phoneNumber)
        assertEquals("Mẹ", state.relationship)
        assertTrue(state.isPrimary)
        assertTrue(state.allowSosAlert)
    }

    @Test
    fun submitInvite_success_setsSuccess() = runBlocking {
        // Fake repository already has 2 contacts by default, and limits max to 2.
        // Let's create a repo with empty list to test successful addition.
        val repo = FakeSafeContactRepository(returnEmptyContacts = true)
        val viewModel = AddContactViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNameChange("Trần Thị Hoa")
        viewModel.onPhoneChange("0987654321")
        viewModel.submitInvite()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isSuccess)
        assertNull(state.errorMessage)
    }

    @Test
    fun submitInvite_error_setsErrorMessage() = runBlocking {
        val repo = FakeSafeContactRepository(shouldReturnError = true)
        val viewModel = AddContactViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNameChange("Trần Thị Hoa")
        viewModel.onPhoneChange("0987654321")
        viewModel.submitInvite()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun userRoleContact_accessDenied() {
        val repo = FakeSafeContactRepository()
        val viewModel = AddContactViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }
}
