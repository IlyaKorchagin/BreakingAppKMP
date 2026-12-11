
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.browser.window
import org.korchagin.kmp.theme.colors.LocalAppColors

@Composable
actual fun VideoPlayer(
    topPadding: Int,
    url: String?,
    urlRutube: String?
) {
    val colors = LocalAppColors.current

    val youtubeUrl = url.orEmpty().trim()
    val rutubeUrl = urlRutube.orEmpty().trim()

    if (youtubeUrl.isBlank() && rutubeUrl.isBlank()) {
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = topPadding.dp,
                start = 16.dp,
                end = 16.dp
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (youtubeUrl.isNotBlank()) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.mainGreen
                ),
                onClick = {
                    val videoId = youtubeUrl
                        .substringAfter("v=", youtubeUrl)
                        .substringBefore("&")
                        .substringAfterLast("/")

                    window.open(
                        "https://www.youtube.com/watch?v=$videoId",
                        "_blank"
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text("Смотреть на YouTube")
            }
        }

        if (rutubeUrl.isNotBlank()) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.mainGreen
                ),
                onClick = {
                    window.open(rutubeUrl, "_blank")
                }
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text("Смотреть на Rutube")
            }
        }
    }
}
