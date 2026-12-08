package org.korchagin.kmp.activity.events


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korchagin.presentation.models.JudgeModel
import com.korchagin.presentation.viewModel.MainViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.korchagin.kmp.theme.colors.LocalAppColors
import org.korchagin.kmp.utils.rememberProtocolOpener

@OptIn(KoinExperimentalAPI::class)
@Composable
fun EventsScreen(
    onEventClick: () -> Unit,
    isAdmin: Boolean
) {
    val mainViewModel = koinViewModel<MainViewModel>()

    val events by mainViewModel.events.collectAsState()
    val currentPupil by mainViewModel.currentPupil.collectAsState()
    val judges by mainViewModel.judges.collectAsState(null)

    val pupil = currentPupil ?: return
    val judgesList = judges ?: emptyList()

    val scope = rememberCoroutineScope()
    val colors = LocalAppColors.current
    val openProtocol = rememberProtocolOpener()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 12.dp,
            bottom = 90.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(
            items = events,
            key = { it.id }
        ) { event ->

            println("EVENT JUDGES - ${event.judges}")

            // Состояние выбора судьи отдельно для каждого события
            var selectedJudge by remember(event.id) {
                mutableStateOf<JudgeModel?>(null)
            }

            val isRegistered = event.participants.values.any {
                it.userId == pupil.id
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.defaultBackground.copy(alpha = 0.75f)
                ),

                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 18.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // Информация о событии
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = event.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textDefault
                        )

                        Text(
                            text = event.data,
                            fontSize = 14.sp,
                            color = colors.textDefault.copy(alpha = 0.7f)
                        )
                    }
                    val isJudgesCountCorrect = event.judges.size >= event.judgesCount

                    val isJudgeRegistered =
                        selectedJudge?.let { "judge_${it.id}" in event.judges } == true
                    val canRegisterJudge = isJudgeRegistered || !isJudgesCountCorrect

                    val protocolUrl = event.protocolUrl

                    if (protocolUrl.isNotBlank()) {
                        // Протокол уже сформирован
                        OutlinedButton(
                            onClick = {
                                openProtocol(protocolUrl)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, colors.mainGreen)
                        ) {
                            Text(
                                text = "Посмотреть протокол",
                                fontWeight = FontWeight.SemiBold,
                                color = colors.mainGreen
                            )
                        }
                    } else {
                        // Протокола ещё нет — показываем переход к баттлу
                        val startBattle = (isAdmin &&
                                isJudgesCountCorrect &&
                                isJudgeRegistered) ||
                                (!isAdmin && isJudgesCountCorrect)

                        Button(
                            enabled = startBattle,
                            onClick = {
                                scope.launch {
                                    mainViewModel.setCurrentEvent(event.id)
                                    onEventClick()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.mainGreen
                            )
                        ) {
                            Text(
                                text = if (isAdmin) "Начать баттл" else "Сетка баттлов",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }


                    if (!isAdmin && event.protocolUrl.isBlank()) {
                        // Регистрация участника
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    if (isRegistered) {
                                        mainViewModel.unregisterToEvent(event)
                                    } else {
                                        mainViewModel.registerToEvent(event)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (isRegistered) {
                                    colors.dislikeColor
                                } else {
                                    colors.mainGreen
                                }
                            )
                        ) {
                            Text(
                                text = if (isRegistered) {
                                    "Отменить регистрацию"
                                } else {
                                    "Зарегистрироваться"
                                },
                                color = if (isRegistered) {
                                    colors.dislikeColor
                                } else {
                                    colors.mainGreen
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (isAdmin && event.protocolUrl.isBlank()) {
                        // Разделитель блока судей

                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(fontWeight = FontWeight.Bold)
                                ) {
                                    append("Судьи ")
                                }

                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Normal,
                                        color = if (isJudgesCountCorrect) {
                                            colors.mainGreen
                                        } else {
                                            colors.dislikeColor
                                        }
                                    )
                                ) {
                                    append("(Назначено: ${event.judges.size} из ${event.judgesCount})")
                                }
                            },
                            fontSize = 15.sp,
                            color = colors.textDefault
                        )

                        MaterialSingleDropdown(
                            items = judgesList,
                            selectedItem = selectedJudge,
                            onItemSelected = {
                                selectedJudge = it
                                mainViewModel.setJudge(it)
                            },
                            label = "Выберите судью"
                        )


                        if (selectedJudge != null) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val judge = selectedJudge ?: return@launch

                                        if (isJudgeRegistered) {
                                            mainViewModel.unregisterJudgeFromEvent(event, judge)
                                        } else if (!isJudgesCountCorrect) {
                                            mainViewModel.registerJudgeToEvent(event, judge)
                                        }
                                    }
                                },
                                enabled = canRegisterJudge,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = 1.5.dp,
                                    color = when {
                                        isJudgeRegistered -> colors.dislikeColor
                                        isJudgesCountCorrect -> Color.Gray
                                        else -> colors.mainGreen
                                    }
                                )
                            ) {
                                Text(
                                    text = when {
                                        isJudgeRegistered -> "Убрать судью"
                                        isJudgesCountCorrect -> "Мест для судей нет"
                                        else -> "Назначить судьёй"
                                    },
                                    color = when {
                                        isJudgeRegistered -> colors.dislikeColor
                                        isJudgesCountCorrect -> Color.Gray
                                        else -> colors.mainGreen
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



