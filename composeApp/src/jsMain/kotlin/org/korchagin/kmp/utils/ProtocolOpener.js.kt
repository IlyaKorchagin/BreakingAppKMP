package org.korchagin.kmp.utils

import androidx.compose.runtime.Composable
import kotlinx.browser.window

@Composable
actual fun rememberProtocolOpener(): (String) -> Unit {

    return { url ->

        if (url.isNotBlank()) {
            window.open(url, "_blank")
        }
    }
}