package com.example.studentpsychologicalsupport.data.remote.dto

data class AddSosNoteRequestDto(
    val content: String,
    val isMisclick: Boolean? = false
)

