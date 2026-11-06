package com.example.studentpsychologicalsupport.ui.screens.personalinfo



import com.example.studentpsychologicalsupport.data.fake.FakeSettingsRepository

import com.example.studentpsychologicalsupport.domain.model.UserRole

import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.runBlocking

import org.junit.Assert.assertEquals

import org.junit.Assert.assertFalse

import org.junit.Assert.assertNotNull

import org.junit.Assert.assertNull

import org.junit.Assert.assertTrue

import org.junit.Test



class PersonalInfoViewModelTest {



    @Test

    fun loadPersonalDetails_asStudent_success_populatesDetails() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        val state = viewModel.uiState.value

        assertFalse(state.isLoading)

        assertFalse(state.isAccessDenied)

        assertNull(state.errorMessage)

        assertNotNull(state.details)

        assertEquals("21120485", state.details?.studentId)

        assertEquals("Nguyễn Văn An", state.details?.fullName)

        assertEquals("0912 345 678", state.phoneInput)

    }



    @Test

    fun loadPersonalDetails_asContact_accessDenied() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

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

    fun loadPersonalDetails_error_setsErrorMessage() = runBlocking {

        val repo = FakeSettingsRepository(shouldReturnError = true)

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        val state = viewModel.uiState.value

        assertFalse(state.isLoading)

        assertNotNull(state.errorMessage)

    }



    @Test

    fun saveChanges_validInput_updatesDetailsAndSetsSuccess() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        viewModel.onPhoneChanged("0987 654 321")

        viewModel.onPersonalEmailChanged("an.new@gmail.com")

        viewModel.onAddressChanged("Địa chỉ mới")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertNull(state.phoneError)

        assertNotNull(state.successMessage)

        assertEquals("0987654321", state.details?.phone)

        assertEquals("an.new@gmail.com", state.details?.personalEmail)

        assertEquals("Địa chỉ mới", state.details?.address)

    }



    @Test

    fun saveChanges_invalidElevenDigitPhone_setsPhoneError() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        viewModel.onPhoneChanged("09123459999")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertNotNull(state.phoneError)

        assertEquals("Số điện thoại không hợp lệ (phải gồm 10 chữ số, đầu 03, 05, 07, 08, 09).", state.phoneError)

        assertNull(state.successMessage)

    }



    @Test

    fun saveChanges_invalidEmailFormat_setsPersonalEmailError() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        viewModel.onPersonalEmailChanged("21522648")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertNotNull(state.personalEmailError)

        assertEquals("Email không đúng định dạng (ví dụ: name@gmail.com).", state.personalEmailError)

        assertNull(state.successMessage)

    }



    @Test

    fun saveChanges_shortAddress_setsAddressError() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        viewModel.onAddressChanged("AB")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertNotNull(state.addressError)

        assertEquals("Địa chỉ cư trú phải có tối thiểu 5 ký tự.", state.addressError)

        assertNull(state.successMessage)

    }



    @Test

    fun saveChanges_invalidPhone_setsPhoneError() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        viewModel.onPhoneChanged("123")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertNotNull(state.phoneError)

        assertNull(state.successMessage)

    }



    @Test

    fun saveChanges_serverError_setsErrorMessage() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        repo.shouldReturnError = true

        viewModel.onPhoneChanged("0987 654 321")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertNotNull(state.errorMessage)

        assertNull(state.successMessage)

    }



    @Test

    fun setEditing_toggle_and_cancel_revertsInputs() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        assertFalse(viewModel.uiState.value.isEditing)



        viewModel.setEditing(true)

        assertTrue(viewModel.uiState.value.isEditing)



        // Modify input values

        viewModel.onPhoneChanged("0999 999 999")

        viewModel.onPersonalEmailChanged("modified@gmail.com")

        viewModel.onAddressChanged("Modified Address")

        assertEquals("0999 999 999", viewModel.uiState.value.phoneInput)



        // Cancel edit

        viewModel.setEditing(false)

        val state = viewModel.uiState.value

        assertFalse(state.isEditing)

        // Should revert back to details values

        assertEquals(state.details?.phone, state.phoneInput)

        assertEquals(state.details?.personalEmail, state.personalEmailInput)

        assertEquals(state.details?.address, state.addressInput)

    }



    @Test

    fun saveChanges_success_exitsEditingMode() = runBlocking {

        val repo = FakeSettingsRepository()

        val viewModel = PersonalInfoViewModel(

            repository = repo,

            userRole = UserRole.STUDENT,

            dispatcher = Dispatchers.Unconfined

        )



        viewModel.setEditing(true)

        assertTrue(viewModel.uiState.value.isEditing)



        viewModel.onPhoneChanged("0912 999 888")

        viewModel.saveChanges()



        val state = viewModel.uiState.value

        assertFalse(state.isEditing)

        assertEquals("0912999888", state.details?.phone)

        assertNotNull(state.successMessage)

    }

}



