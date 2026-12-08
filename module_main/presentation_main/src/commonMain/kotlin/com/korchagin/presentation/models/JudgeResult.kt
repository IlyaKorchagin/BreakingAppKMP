package com.korchagin.presentation.models

import androidx.compose.runtime.Immutable

@Immutable
data class JudgeResult(
    val judgeName:String,
    val winnerId:String,
    val isVoted: Boolean = false
)
