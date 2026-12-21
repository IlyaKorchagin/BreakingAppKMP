package org.korchagin.kmp.activity.adminMain.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import breakingkmpapp.composeapp.generated.resources.Res
import breakingkmpapp.composeapp.generated.resources.events
import breakingkmpapp.composeapp.generated.resources.logout
import org.jetbrains.compose.resources.painterResource
import org.korchagin.kmp.theme.colors.LocalAppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    currentDestination: AdminDestination,
    onProfileClick: () -> Unit,
    onEventsClick: () -> Unit,
    onBack: () -> Unit,
    onLogoutClick: () -> Unit,
    title: String = currentDestination.title,
    content: @Composable () -> Unit
) {
    val colors = LocalAppColors.current
    val isBackEnabled = currentDestination != AdminDestination.Home

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize(),

        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(35.dp)
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isBackEnabled) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = colors.textDefault
                        )
                    }
                }

                Text(
                    text = title,
                    color = colors.textDefault,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                when (currentDestination) {
                    AdminDestination.Home -> {
                        IconButton(onClick = onEventsClick) {
                            Icon(
                                painter = painterResource(Res.drawable.events),
                                contentDescription = "События",
                                tint = colors.textDefault
                            )
                        }

                        IconButton(onClick = onProfileClick) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "Профиль",
                                tint = colors.textDefault
                            )
                        }
                    }

                    AdminDestination.Profile -> {
                        IconButton(onClick = onLogoutClick) {
                            Icon(
                                painter = painterResource(Res.drawable.logout),
                                contentDescription = "Выйти",
                                tint = colors.textDefault
                            )
                        }
                    }

                    else -> Unit
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content()
        }
    }
}