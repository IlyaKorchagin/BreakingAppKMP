package org.korchagin.kmp.activity.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.korchagin.presentation.viewModel.MainViewModel
import com.korchagin.presentation_auth.viewModel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.korchagin.kmp.theme.colors.LocalAppColors
import team.platforma.infoteam.theme.typography.FontWeights
import team.platforma.infoteam.theme.typography.Typography
import kotlin.time.Duration.Companion.milliseconds

@OptIn(KoinExperimentalAPI::class)
@Composable
fun AuthScreen(
    onBack: () -> Unit,
    onAdminSuccess: () -> Unit,
    onUserSuccess: () -> Unit,
    onRegistration: () -> Unit,
    onPasswordRecovery: () -> Unit
) {
    val authViewModel = koinViewModel<AuthViewModel>()
    val mainViewModel = koinViewModel<MainViewModel>()

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val registrationHyperlinkText = "Регистрация"//stringResource(id = R.string.registrate)
    val forgetPasswordHyperlinkText = "Забыли пароль?"//stringResource(id = R.string.forgetPassword)
    val registrationString = buildAnnotatedString {
        append("Ещё нет аккаунта?")
        append(" ")
        val start = length
        val end = length + registrationHyperlinkText.length
        addStringAnnotation(tag = "terms", annotation = "", start = start, end = end)
        withStyle(
            style = SpanStyle(
                textDecoration = TextDecoration.Underline,
                //  color = colorResource(id = R.color.main_green),
            ),
        ) {
            append(registrationHyperlinkText)
        }
    }
    val passwordRecoveryString = buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                //  color = colorResource(id = R.color.main_green),
            ),
        ) {
            append(forgetPasswordHyperlinkText)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            val appColors = LocalAppColors.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.88f))
                    .border(
                        width = 2.dp,
                        color = appColors.mainGreen.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Войти в приложение BreakingApp",//stringResource(R.string.enterToAppTitle),
                    style = Typography.text2xl(FontWeights.SemiBold),
                )

                Spacer(modifier = Modifier.height(20.dp))


                OutlinedTextField(
                    value = email,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Next
                    ),
                    label = { Text(text = "Электронная почта"/*stringResource(id = R.string.email)*/) },
                    placeholder = { Text(text = "Ваша электронная почта"/* stringResource(id = R.string.yourEmail)*/) },
                    onValueChange = {
                        email = it
                    }
                )

                OutlinedTextField(
                    value = password,
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (password.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    passwordVisible = !passwordVisible
                                }
                            ) {
                                Icon(
                                    tint = appColors.mainGreen,
                                    imageVector = if (passwordVisible) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = if (passwordVisible) {
                                        "Скрыть пароль"
                                    } else {
                                        "Показать пароль"
                                    }
                                )
                            }
                        }
                    },
                    label = { Text(text = "Пароль") },
                    placeholder = { Text(text = "Ваш пароль") },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    onValueChange = {
                        password = it
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = passwordRecoveryString,
                    style = Typography.textLg(FontWeights.Medium),
                    modifier = Modifier.clickable {
                        onPasswordRecovery()
                       })

                val normalizedEmail = email.trim().lowercase()
                Button(
                    enabled = normalizedEmail.isNotEmpty() && password.isNotEmpty(),
                    onClick = {
                        scope.launch {
                            authViewModel.logIn(
                                normalizedEmail, password,
                                onSuccess = {
                                    scope.launch {
                                        val user = authViewModel.authState
                                            .filterNotNull()
                                            .first()

                                        println("✅ Вход выполнен: ${user.email}")

                                        try {
                                            mainViewModel.saveCurrentFcmToken(user.uid)
                                            println("✅ FCM-токен действительно сохранён для UID: ${user.uid}")
                                        } catch (e: Exception) {
                                            println("❌ Ошибка сохранения FCM-токена: ${e.message}")
                                        }

// Продолжаем вход, даже если сохранение токена не удалось.
                                        mainViewModel.loadCurrentUser(
                                            currentUser = user.email ?: ""
                                        )

                                        delay(300.milliseconds)

                                        if (mainViewModel.currentPupil.value?.role == "admin") {
                                            onAdminSuccess()
                                       } else {
                                            onUserSuccess()
                                        }
                                    }
                                },
                                onError = { e ->
                                    scope.launch { snackbarHostState.showSnackbar("Что-то пошло не так! Проверьте почту и пароль!") }
                                })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, start = 30.dp, end = 30.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(
                        text = "Войти"/*stringResource(R.string.enter)*/,
                        style = Typography.text2xl(FontWeights.SemiBold)
                    )

                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = registrationString,
                    style = Typography.textLg(FontWeights.Medium),
                    modifier = Modifier.clickable {
                        onRegistration()
                     //   fragmentNavigator.navigate(RegistrationFragment)
                    })
            }
        }
    }
}
