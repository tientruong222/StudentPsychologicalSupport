package com.example.studentpsychologicalsupport.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Tiện ích ngày giờ cố định theo múi giờ Việt Nam (Asia/Ho_Chi_Minh, GMT+7).
 * Đảm bảo dữ liệu gửi lên Backend Spring Boot (LocalDateTime) và hiển thị trên ứng dụng
 * luôn nhất quán bất kể thiết bị/máy ảo Android đang đặt múi giờ UTC hay múi giờ khác.
 */
object VietnamTime {

    val ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

    private val ISO_SECONDS_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    private val DISPLAY_DATE_TIME_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")
    private val DISPLAY_DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    /** Chuyển epoch millis thành chuỗi ISO LocalDateTime theo giờ Việt Nam (`yyyy-MM-dd'T'HH:mm:ss`). */
    fun formatEpochAsIsoLocal(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZONE)
            .toLocalDateTime()
            .format(ISO_SECONDS_FMT)

    /**
     * Phân tích chuỗi thời gian từ Backend:
     * - Nếu có hậu tố múi giờ (`Z` hoặc `±HH:MM`) thì quy đổi sang giờ Việt Nam.
     * - Nếu không có hậu tố múi giờ thì xem là `LocalDateTime` giờ Việt Nam.
     */
    fun parseToLocalDateTime(raw: String?): LocalDateTime? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        return runCatching {
            OffsetDateTime.parse(value).atZoneSameInstant(ZONE).toLocalDateTime()
        }.getOrElse {
            runCatching {
                LocalDateTime.parse(value.replace(" ", "T"))
            }.getOrElse {
                runCatching {
                    LocalDate.parse(value).atStartOfDay()
                }.getOrNull()
            }
        }
    }

    /** Định dạng chuỗi ngày giờ thành `"HH:mm dd/MM/yyyy"`; trả `null` nếu rỗng, giữ nguyên nếu không parse được. */
    fun formatDisplayDateTime(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        val parsed = parseToLocalDateTime(value) ?: return value
        return parsed.format(DISPLAY_DATE_TIME_FMT)
    }

    /** Định dạng chuỗi ngày giờ thành `"dd/MM/yyyy"`; trả `null` nếu rỗng, giữ nguyên nếu không parse được. */
    fun formatDisplayDate(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        val parsed = parseToLocalDateTime(value) ?: return value
        return parsed.format(DISPLAY_DATE_FMT)
    }
}
