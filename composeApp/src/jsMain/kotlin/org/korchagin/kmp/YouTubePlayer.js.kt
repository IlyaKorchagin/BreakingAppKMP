
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.browser.document
import org.w3c.dom.HTMLDivElement
import org.w3c.dom.HTMLIFrameElement
@Composable
actual fun VideoPlayer(
    topPadding: Int,
    url: String?,
    urlRutube: String?
) {
    val containerId = "video-player-container"

    LaunchedEffect(url, urlRutube, topPadding) {
        val root = document.getElementById("root") as? HTMLDivElement

        if (root == null) {
            console.warn("Root not found")
            return@LaunchedEffect
        }

        // Удаляем предыдущий плеер
        document.getElementById(containerId)?.remove()

        val youtubeUrl = url.orEmpty().trim()
        val rutubeUrl = urlRutube.orEmpty().trim()

        // Если обе ссылки отсутствуют — ничего не создаём
        if (youtubeUrl.isBlank() && rutubeUrl.isBlank()) {
            return@LaunchedEffect
        }

        val container = document.createElement("div") as HTMLDivElement

        container.id = containerId
        container.style.apply {
            width = "95%"
            height = "360px"
            position = "absolute"
            top = "${topPadding}px"
            left = "50%"
            transform = "translateX(-50%)"
            zIndex = "1000"
            backgroundColor = "black"
        }

        val iframe = document.createElement("iframe") as HTMLIFrameElement

        val videoUrl = when {
            rutubeUrl.isNotBlank() -> {
                val cleanUrl = rutubeUrl.trimEnd('/')
                val videoId = cleanUrl.substringAfterLast("/")
                "https://rutube.ru/play/embed/$videoId"
            }

            youtubeUrl.isNotBlank() -> {
                "https://www.youtube.com/embed/$youtubeUrl?autoplay=1&mute=1"
            }

            else -> return@LaunchedEffect
        }

        iframe.src = videoUrl
        iframe.width = "100%"
        iframe.height = "360"
        iframe.style.border = "none"

        iframe.setAttribute("allowfullscreen", "true")
        iframe.setAttribute(
            "allow",
            "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
        )

        container.appendChild(iframe)
        root.appendChild(container)
    }

    DisposableEffect(Unit) {
        onDispose {
            document.getElementById(containerId)?.remove()
        }
    }
}