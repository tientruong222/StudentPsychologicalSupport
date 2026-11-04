package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataPrivacyViewModelTest {

    @After
    fun clearDraft() {
        RegistrationDraft.clear()
    }

    @Test
    fun confirmIsEnabledOnlyWhenAllFourScopesAreChecked() {
        val viewModel = DataPrivacyViewModel()
        ConsentScopes.ALL.drop(1).forEach { viewModel.onConsentChange(it, true) }
        assertFalse(viewModel.uiState.value.isConfirmEnabled)

        viewModel.onConsentChange(ConsentScopes.ALL.first(), true)
        assertTrue(viewModel.uiState.value.isConfirmEnabled)

        viewModel.onConsentChange(ConsentScopes.WORKING_HOURS, false)
        assertFalse(viewModel.uiState.value.isConfirmEnabled)
    }

    @Test
    fun confirmWithMissingScopeShowsErrorAndDoesNotContinue() {
        val viewModel = DataPrivacyViewModel()
        viewModel.onConsentChange(ConsentScopes.DATA_PURPOSE, true)

        var continued = false
        viewModel.confirmConsent { continued = true }

        assertFalse(continued)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun duringRegistrationConfirmStoresScopesForOtpStep() {
        RegistrationDraft.start("21520001", "21520001@gm.uit.edu.vn", "MatKhau@123")
        val viewModel = DataPrivacyViewModel()
        ConsentScopes.ALL.forEach { viewModel.onConsentChange(it, true) }

        var continued = false
        viewModel.confirmConsent { continued = true }

        assertTrue(continued)
        assertEquals(ConsentScopes.ALL, RegistrationDraft.consentScopes)
    }
}
