package org.korchagin.kmp.utils

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

@Composable
actual fun rememberProtocolOpener(): (String) -> Unit {

    val context = LocalContext.current

    return { url ->

        if (url.isNotBlank()) {

            val uri = url.toUri()

            val browserPackages = listOf(
                "com.android.chrome",
                "com.sec.android.app.sbrowser",
                "org.mozilla.firefox",
                "com.brave.browser",
                "com.microsoft.emmx"
            )

            var opened = false

            // Сначала пробуем открыть через установленный браузер
            for (browser in browserPackages) {

                if (opened) break

                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        uri
                    ).apply {
                        setPackage(browser)
                    }

                    context.startActivity(intent)
                    opened = true

                } catch (_: ActivityNotFoundException) {
                    // Пробуем следующий браузер
                }
            }

            // Если ни один из известных браузеров не установлен
            if (!opened) {
                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        uri
                    )

                    context.startActivity(intent)

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}