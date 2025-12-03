package com.example.models

import kotlinx.serialization.Serializable

@Serializable
data class ErrorMessage(
    val error: String,
    val details: String? = null,
    val field: String? = null
)