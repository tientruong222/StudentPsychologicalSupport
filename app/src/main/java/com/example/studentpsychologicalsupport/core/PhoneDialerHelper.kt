package com.example.studentpsychologicalsupport.core

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Chuẩn hóa số điện thoại và mở ứng dụng gọi điện (ACTION_DIAL) an toàn trên Android 11+.
 * Không dùng resolveActivity() để tránh bị Package Visibility chặn oan.
 */
object PhoneDialerHelper {

    private const val MIN_PHONE_DIGITS = 3
    private const val PLACEHOLDER_PHONE = "TODO_PROVIDE_BY_OWNER"

    fun sanitizePhone(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        if (trimmed.equals(PLACEHOLDER_PHONE, ignoreCase = true)) return null

        val builder = StringBuilder()
        trimmed.forEachIndexed { index, ch ->
            when {
                ch.isDigit() -> builder.append(ch)
                ch == '+' && index == 0 -> builder.append(ch)
            }
        }
        val cleaned = builder.toString()
        val digitCount = cleaned.count { it.isDigit() }
        return if (digitCount >= MIN_PHONE_DIGITS) cleaned else null
    }

    fun resolveCallablePhone(
        primary: String?,
        fallback: String = EmergencyContacts.getEffectiveEmergencyNumber()
    ): String {
        return sanitizePhone(primary)
            ?: sanitizePhone(fallback)
            ?: EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER
    }

    fun openDialer(context: Context, rawPhone: String?): Boolean {
        val dialable = sanitizePhone(rawPhone) ?: return false
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$dialable")
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return try {
            context.startActivity(dialIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
