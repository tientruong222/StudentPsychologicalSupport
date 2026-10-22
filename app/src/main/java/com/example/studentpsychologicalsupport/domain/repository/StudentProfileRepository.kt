package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.CounselorGuidance
import com.example.studentpsychologicalsupport.domain.model.StudentProfile

/**
 * Interface Repository quản lý dữ liệu hồ sơ sinh viên và hướng dẫn tham vấn (Fake-first, Remote-ready).
 * Tuân thủ Clean Architecture và ARCHITECTURE.md mục 4.
 */
interface StudentProfileRepository {
    suspend fun getStudentProfile(): Result<StudentProfile>
    suspend fun getCounselorGuidances(): Result<List<CounselorGuidance>>
    suspend fun logout(): Result<Unit>
}
