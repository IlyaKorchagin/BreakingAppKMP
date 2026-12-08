package org.korchagin.kmp.activity.battle.utils

import com.korchagin.module_common.Rounds

fun getRoundTitle(round: String): String {
    return when (round) {
        Rounds.TOP32.name -> "TOP 32"
        Rounds.TOP16.name -> "TOP 16"
        Rounds.TOP8.name -> "TOP 8"
        Rounds.TOP4.name -> "TOP 4"
        Rounds.BIG_FINAL.name -> "Большой финал"
        Rounds.LITTLE_FINAL.name -> "Малый финал"
        else -> round
    }
}