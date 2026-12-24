package org.korchagin.kmp.helper

import com.korchagin.presentation.constants.AIRBABY
import com.korchagin.presentation.constants.AIRFLARE
import com.korchagin.presentation.constants.BACKSPIN
import com.korchagin.presentation.constants.CRICKET
import com.korchagin.presentation.constants.DOUBLE
import com.korchagin.presentation.constants.ELBOW_AIRFLARE
import com.korchagin.presentation.constants.FLARE
import com.korchagin.presentation.constants.FOUR_STEPS
import com.korchagin.presentation.constants.GRABMILL
import com.korchagin.presentation.constants.HALO
import com.korchagin.presentation.constants.HANDSTAND
import com.korchagin.presentation.constants.HEADSPIN
import com.korchagin.presentation.constants.HORIZONT
import com.korchagin.presentation.constants.INVERT
import com.korchagin.presentation.constants.JACKHAMMER
import com.korchagin.presentation.constants.MUCHMILL
import com.korchagin.presentation.constants.NINETYNINE
import com.korchagin.presentation.constants.ONE_HAND
import com.korchagin.presentation.constants.PUSHUPS
import com.korchagin.presentation.constants.RUSSIAN_STEPS
import com.korchagin.presentation.constants.SIX_STEPS
import com.korchagin.presentation.constants.SIX_TO_COFFEE_STEPS
import com.korchagin.presentation.constants.SIX_TO_PRETZEL
import com.korchagin.presentation.constants.SIX_TO_RUSSIAN_STEPS
import com.korchagin.presentation.constants.SIX_TO_THREE_STEPS
import com.korchagin.presentation.constants.SUPERMAN
import com.korchagin.presentation.constants.THREE_ONE_LEG_STEPS
import com.korchagin.presentation.constants.THREE_STEPS
import com.korchagin.presentation.constants.TOMBSTONE
import com.korchagin.presentation.constants.UFO
import com.korchagin.presentation.constants.WEB
import com.korchagin.presentation.constants.WINDMILL
import com.korchagin.presentation.constants.WINDMILL_TO_HANDSTAND
import com.korchagin.presentation.constants.WOLF

fun getRecordUnit(title: String): String {
    return when (title) {

        // Секунды
        AIRBABY,
        ONE_HAND,
        INVERT,
        HANDSTAND,
        HORIZONT -> "сек."

        // Повторения
        PUSHUPS -> "раз"

        // Обороты
        WINDMILL,
        FLARE,
        AIRFLARE,
        HEADSPIN,
        BACKSPIN,
        HALO,
        CRICKET,
        UFO,
        WEB,
        JACKHAMMER,
        NINETYNINE,
        WOLF,
        MUCHMILL,
        GRABMILL,
        ELBOW_AIRFLARE,
        INVERT,
        ONE_HAND,
        DOUBLE,
        AIRBABY,
        SUPERMAN,
        TOMBSTONE,
        WINDMILL_TO_HANDSTAND -> "об."

        // Шаги
        SIX_STEPS,
        FOUR_STEPS,
        THREE_STEPS,
        RUSSIAN_STEPS,
        SIX_TO_THREE_STEPS,
        SIX_TO_PRETZEL,
        SIX_TO_RUSSIAN_STEPS,
        THREE_ONE_LEG_STEPS,
        SIX_TO_COFFEE_STEPS -> "шаг."

        else -> "раз"
    }
}