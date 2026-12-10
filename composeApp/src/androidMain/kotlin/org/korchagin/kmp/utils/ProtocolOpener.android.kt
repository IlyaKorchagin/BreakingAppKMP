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

            val viewUrl = url
                .replace("/edit", "/preview")

            val uri = viewUrl.toUri()

            val browserPackages = listOf(
                "com.android.chrome",
                "com.sec.android.app.sbrowser",
                "org.mozilla.firefox",
                "com.brave.browser",
                "com.microsoft.emmx"
            )

            var opened = false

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

            if (!opened) {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, uri)
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}