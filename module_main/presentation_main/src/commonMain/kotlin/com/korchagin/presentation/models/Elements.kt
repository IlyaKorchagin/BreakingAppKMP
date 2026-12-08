package com.korchagin.presentation.models

import androidx.compose.runtime.Immutable

@Immutable
data class Elements(
    val icon: String?,
    val title: String,
    val block_description: String,
    val progress: Float?,
    val record: Int
)
