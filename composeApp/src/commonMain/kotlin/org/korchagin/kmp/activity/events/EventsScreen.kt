package org.korchagin.kmp.activity.events

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    var nominationErrors by remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = 90.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(
            items = events,
            key = { it.id }
        ) { event ->

            LaunchedEffect(event.id, event.currentNominationId) {
                nominationErrors = nominationErrors - event.id
            }

            println("EVENT JUDGES - ${event.nominationConfig[event.currentNominationId]?.judges}")

            var selectedJudge by remember(event.id) {
                mutableStateOf<JudgeModel?>(null)
            }

            val currentNomination = event.nominationConfig[event.currentNominationId]

            val pupilAge = remember(pupil.born, event.data) {
                val birthYear = pupil.born
                    .substringAfterLast(" ")
                    .toIntOrNull()

                val eventYear = event.data
                    .substringAfterLast(".")
                    .toIntOrNull()

                if (birthYear != null && eventYear != null) {
                    eventYear - birthYear
                } else {
                    null
                }
            }

            val isEligibleForNomination = currentNomination?.let { nomination ->
                val ageMatches = pupilAge != null &&
                        pupilAge in nomination.minAge..nomination.maxAge

                val genderMatches = nomination.gender == null ||
                        nomination.gender == pupil.gender

                ageMatches && genderMatches
            } ?: false

            // Все готовые протоколы
            val readyProtocols = event.protocolUrls.filterValues {
                it.isNotBlank()
            }

            // Протокол текущей номинации
            val protocolUrl = event.protocolUrls[event.currentNominationId].orEmpty()

            // Судьи текущей номинации
            val nominationConfig =
                event.nominationConfig[event.currentNominationId]

            val nominationJudges = nominationConfig?.judges.orEmpty()
            val judgesCount = nominationConfig?.judgesCount ?: 0

            val assignedJudgesCount =
                nominationJudges.count { it.value }

            val isJudgesCountCorrect =
                judgesCount > 0 && assignedJudgesCount == judgesCount

            val isJudgeRegistered =
                selectedJudge?.let {
                    nominationJudges["judge_${it.id}"] == true
                } == true

            val canRegisterJudge =
                isJudgeRegistered || assignedJudgesCount < judgesCount

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.defaultBackground.copy(alpha = 0.75f)
                )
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

                    // Все готовые протоколы
                    if (readyProtocols.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Готовые протоколы",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textDefault
                            )

                            readyProtocols.forEach { (nominationId, url) ->
                                OutlinedButton(
                                    onClick = {
                                        openProtocol(url)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        colors.mainGreen
                                    )
                                ) {
                                    Text(
                                        text = "Номинация $nominationId",
                                        color = colors.mainGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Если текущая номинация ещё не завершена
                    if (protocolUrl.isBlank()) {

                        // Проверка возможности запуска баттла
                        val startBattle = if (isAdmin) {
                            isJudgesCountCorrect &&
                                    isJudgeRegistered &&
                                    event.currentNominationId.isNotBlank()
                        } else {
                            event.currentNominationId.isNotBlank() &&
                                    isEligibleForNomination
                        }

                        if (readyProtocols.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 6.dp),
                                color = colors.textDefault.copy(alpha = 0.15f)
                            )
                        }

                        // Запуск баттла
                        Button(
                            enabled = startBattle,
                            onClick = {
                                scope.launch {
                                    val nominationParticipants = event.participants.values
                                        .filter { it.nominationId == event.currentNominationId }

                                    if (nominationParticipants.size <= 4) {
                                        nominationErrors = nominationErrors + (
                                                event.id to
                                                        "Недостаточно участников. Для проведения номинации необходимо минимум 5 человек."
                                                )
                                        return@launch
                                    }

                                    nominationErrors = nominationErrors - event.id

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
                                text = if (isAdmin) {
                                    "Начать баттл: ${event.currentNominationId}"
                                } else {
                                    "Сетка баттлов: ${event.currentNominationId}"
                                },
                                color = colors.textDefault,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        nominationErrors[event.id]?.let { message ->
                            Text(
                                text = message,
                                color = Color.Red,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        val registeredParticipant = event.participants.values.firstOrNull {
                            it.userId == pupil.id
                        }

                        val isRegistered = registeredParticipant != null

                        val registeredNominationId = registeredParticipant?.nominationId

                        val hasProtocol = registeredNominationId
                            ?.let { event.protocolUrls[it] }
                            .isNullOrBlank()
                            .not()

                        // Регистрация участника
                        if (!isAdmin && !hasProtocol) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        if (isRegistered) {
                                            mainViewModel.unregisterToEvent(event)
                                        } else {
                                            if (!isEligibleForNomination) return@launch
                                            mainViewModel.registerToEvent(event)
                                        }
                                    }
                                },
                                enabled = isRegistered || isEligibleForNomination,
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

                        // Назначение судей
                        if (isAdmin) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append("Судьи — ${nominationConfig?.title.orEmpty()} ")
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
                                        append(
                                            "(Назначено: $assignedJudgesCount из $judgesCount)"
                                        )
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
                                            val judge = selectedJudge
                                                ?: return@launch

                                            if (isJudgeRegistered) {
                                                mainViewModel.unregisterJudgeFromEvent(
                                                    event,
                                                    judge
                                                )
                                            } else if (assignedJudgesCount < judgesCount) {
                                                mainViewModel.registerJudgeToEvent(
                                                    event,
                                                    judge
                                                )
                                            }
                                        }
                                    },
                                    enabled = canRegisterJudge,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = when {
                                            isJudgeRegistered ->
                                                colors.dislikeColor

                                            isJudgesCountCorrect ->
                                                Color.Gray

                                            else ->
                                                colors.mainGreen
                                        }
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            isJudgeRegistered ->
                                                "Убрать судью"

                                            isJudgesCountCorrect ->
                                                "Мест для судей нет"

                                            else ->
                                                "Назначить судьёй"
                                        },
                                        color = when {
                                            isJudgeRegistered ->
                                                colors.dislikeColor

                                            isJudgesCountCorrect ->
                                                Color.Gray

                                            else ->
                                                colors.mainGreen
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
}
