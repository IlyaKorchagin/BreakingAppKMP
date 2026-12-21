package org.korchagin.kmp.activity.userMain.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import breakingkmpapp.composeapp.generated.resources.Res
import breakingkmpapp.composeapp.generated.resources.logout
import org.jetbrains.compose.resources.painterResource
import org.korchagin.kmp.activity.userMain.ranking.TopBarRatingActions
import org.korchagin.kmp.theme.colors.LocalAppColors

private val userDestinations = listOf(
    UserDestination.Home,
    UserDestination.Ratings,
    UserDestination.Records,
    UserDestination.Bboys,
    UserDestination.Events
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScaffold(
    currentDestination: UserDestination,
    onDestinationSelected: (UserDestination) -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit,
    onLogoutClick: () -> Unit,
    title: String = currentDestination.title,
    content: @Composable () -> Unit
) {
    val colors = LocalAppColors.current
    val showBackButton = currentDestination !in userDestinations
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val selectedColor = colors.mainGreen
    val unselectedColor = colors.textDefault.copy(alpha = 0.9f)

    val navigationBarColors = NavigationBarItemDefaults.colors(
        selectedIconColor = selectedColor,
        selectedTextColor = selectedColor,
        indicatorColor = selectedColor.copy(alpha = 0.15f),
        unselectedIconColor = unselectedColor,
        unselectedTextColor = unselectedColor
    )

    val navigationRailColors = NavigationRailItemDefaults.colors(
        selectedIconColor = selectedColor,
        selectedTextColor = selectedColor,
        indicatorColor = selectedColor.copy(alpha = 0.15f),
        unselectedIconColor = unselectedColor,
        unselectedTextColor = unselectedColor
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val isLandscape = maxWidth > maxHeight
        val isMainDestination = currentDestination in userDestinations

        val showBottomBar = !isLandscape && isMainDestination
        val showNavigationRail = isLandscape && isMainDestination

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,

            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(35.dp)
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад"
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
                        UserDestination.Home -> {
                            IconButton(onClick = onProfileClick) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Профиль"
                                )
                            }
                        }

                        UserDestination.Profile -> {
                            IconButton(onClick = onLogoutClick) {
                                Icon(
                                    painter = painterResource(Res.drawable.logout),
                                    contentDescription = "Выйти"
                                )
                            }
                        }

                        UserDestination.Ratings,
                        UserDestination.Records -> {
                            TopBarRatingActions()
                        }

                        else -> Unit
                    }
                }
            },

            bottomBar = {
                if (showBottomBar) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                colors.defaultBackground.copy(alpha = 0.75f)
                            )
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .height(56.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        userDestinations.forEach { destination ->
                            val selected = currentDestination == destination

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        onDestinationSelected(destination)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(destination.icon),
                                    contentDescription = destination.title,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (selected) {
                                        selectedColor
                                    } else {
                                        unselectedColor
                                    }
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = destination.title,
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp,
                                    color = if (selected) {
                                        selectedColor
                                    } else {
                                        unselectedColor
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        start = innerPadding.calculateStartPadding(
                            LayoutDirection.Ltr
                        ),
                        end = innerPadding.calculateEndPadding(
                            LayoutDirection.Ltr
                        )
                    )
            ) {
                if (showNavigationRail) {
                    NavigationRail(
                        containerColor = colors.defaultBackground.copy(alpha = 0.35f)
                    ) {
                        userDestinations.forEach { destination ->
                            NavigationRailItem(
                                selected = currentDestination == destination,
                                onClick = {
                                    onDestinationSelected(destination)
                                },
                                icon = {
                                    NavigationDestinationIcon(destination)
                                },
                                label = {
                                    Text(destination.title)
                                },
                                colors = navigationRailColors
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun NavigationDestinationIcon(
    destination: UserDestination
) {
    Icon(
        painter = painterResource(destination.icon),
        contentDescription = destination.title
    )
}
