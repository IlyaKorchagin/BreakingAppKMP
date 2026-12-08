package com.korchagin.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ProtocolResponse(
    val status: String,
    val eventId: String? = null,
    val event: String? = null,
    val spreadsheetId: String? = null,
    val spreadsheetUrl: String? = null,
    val message: String? = null
)