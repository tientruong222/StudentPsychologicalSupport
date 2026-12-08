package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.ConsentStatusResponseDto
import com.example.studentpsychologicalsupport.data.remote.api.GrantConsentRequestDto
import com.example.studentpsychologicalsupport.data.remote.api.StudentConsentApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import com.example.studentpsychologicalsupport.domain.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import retrofit2.Response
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

    @Test
    fun loggedInMode_loadsConsentsFromGetAndSubmitsPostGrant() = runBlocking {
        val sm = SessionManager(mutableMapOf())
        sm.saveSession(
            UserSession(
                userId = 7,
                username = "21520001",
                fullName = "Sinh viên A",
                studentCode = "21520001",
                role = "STUDENT",
                tokens = AuthTokens("acc-privacy", "ref-privacy")
            )
        )
        var capturedScopes: List<String>? = null
        val fakeConsentApi = object : StudentConsentApiService {
            override suspend fun getConsents(authorization: String): Response<ApiResponseDto<List<ConsentStatusResponseDto>>> {
                assertEquals("Bearer acc-privacy", authorization)
                return Response.success(
                    ApiResponseDto(
                        code = 200,
                        message = "OK",
                        data = ConsentScopes.ALL.map { ConsentStatusResponseDto(scope = it, granted = true) }
                    )
                )
            }

            override suspend fun grantConsents(
                authorization: String,
                request: GrantConsentRequestDto
            ): Response<ApiResponseDto<List<ConsentStatusResponseDto>>> {
                assertEquals("Bearer acc-privacy", authorization)
                capturedScopes = request.scopes
                return Response.success(
                    ApiResponseDto(
                        code = 200,
                        message = "Đã ghi nhận chấp thuận",
                        data = request.scopes.map { ConsentStatusResponseDto(scope = it, granted = true) }
                    )
                )
            }
        }

        val viewModel = DataPrivacyViewModel(
            consentApiService = fakeConsentApi,
            explicitSessionManager = sm,
            mainDispatcher = Dispatchers.Unconfined,
            ioDispatcher = Dispatchers.Unconfined
        )

        assertEquals(ConsentScopes.ALL, viewModel.uiState.value.grantedScopes)
        var continued = false
        viewModel.confirmConsent { continued = true }

        assertTrue(continued)
        assertTrue(viewModel.uiState.value.isSuccess)
        assertEquals(ConsentScopes.ALL.sorted(), capturedScopes)
    }
}
