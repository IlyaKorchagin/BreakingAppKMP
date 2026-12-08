package org.korchagin.kmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import dev.gitlive.firebase.storage.Data
import org.khronos.webgl.Uint8Array
import org.khronos.webgl.set

@Composable
actual fun GifImage(
    drawable: String,
    onLoaded: () -> Unit
) {
    androidx.compose.material3.Text(
        text = "BreakingApp",
        color = androidx.compose.ui.graphics.Color.White,
        fontSize = 32.sp
    )

    androidx.compose.runtime.LaunchedEffect(Unit) {
        onLoaded()
    }
}

/*@Composable
actual fun GifImage(
    drawable: String,
    onLoaded: () -> Unit
) {

    DisposableEffect(drawable) {
        val img = document.createElement("img") as HTMLImageElement
        img.src = drawable
        img.style.width = "50%"
        img.style.height = "50%"
        img.style.position = "absolute"
        img.style.top = "50%"
        img.style.left = "50%"
        img.style.transform = "translate(-50%, -50%)"
        img.style.zIndex = "999"

        val root = document.getElementById("root")
        root?.appendChild(img)

        onDispose {
            root?.removeChild(img)
        }
    }
}*/

actual val currentPlatform: PlatformType
    get() = PlatformType.JS


actual fun ByteArray.toFirebaseData(): Data {
    val uint8Array = Uint8Array(this.size)
    for (i in indices) {
        uint8Array[i] = (this[i].toInt() and 0xFF).toByte()
    }
    return Data(uint8Array)
}