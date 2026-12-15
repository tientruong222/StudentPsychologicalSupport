package com.example.studentpsychologicalsupport.push

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class FcmRefreshEvent(
    val type: String,
    val targetId: String? = null
)

/**
 * Kênh sự kiện nội bộ giúp các màn hình đang mở tự động làm mới ngay khi FCM đến ở foreground.
 */
object FcmRefreshBus {
    private val _events = MutableSharedFlow<FcmRefreshEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<FcmRefreshEvent> = _events.asSharedFlow()

    fun emit(type: String, targetId: String? = null) {
        _events.tryEmit(FcmRefreshEvent(type = type, targetId = targetId))
    }
}
