package org.korchagin.kmp.activity.userMain.homeScreen.screenItems

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.korchagin.presentation.constants.AIRBABY
import com.korchagin.presentation.constants.AIRFLARE
import com.korchagin.presentation.constants.BACKSPIN
import com.korchagin.presentation.constants.CRICKET
import com.korchagin.presentation.constants.DOUBLE
import com.korchagin.presentation.constants.ELBOW_AIRFLARE
import com.korchagin.presentation.constants.FLARE
import com.korchagin.presentation.constants.FOUR_STEPS
import com.korchagin.presentation.constants.GRABMILL
import com.korchagin.presentation.constants.HALO
import com.korchagin.presentation.constants.HANDSTAND
import com.korchagin.presentation.constants.HAND_JUMP
import com.korchagin.presentation.constants.HAND_TOUCH_LEGS
import com.korchagin.presentation.constants.HAND_WALK
import com.korchagin.presentation.constants.HEADSPIN
import com.korchagin.presentation.constants.HORIZONT
import com.korchagin.presentation.constants.INVERT
import com.korchagin.presentation.constants.JACKHAMMER
import com.korchagin.presentation.constants.LOCK
import com.korchagin.presentation.constants.MUCHMILL
import com.korchagin.presentation.constants.NINETYNINE
import com.korchagin.presentation.constants.ONE_HAND
import com.korchagin.presentation.constants.PRESS_TO_HANDSTAND
import com.korchagin.presentation.constants.PUSHUPS
import com.korchagin.presentation.constants.RUSSIAN_STEPS
import com.korchagin.presentation.constants.SIX_STEPS
import com.korchagin.presentation.constants.SIX_TO_COFFEE_STEPS
import com.korchagin.presentation.constants.SIX_TO_PRETZEL
import com.korchagin.presentation.constants.SIX_TO_RUSSIAN_STEPS
import com.korchagin.presentation.constants.SIX_TO_THREE_STEPS
import com.korchagin.presentation.constants.SUPERMAN
import com.korchagin.presentation.constants.THREE_ONE_LEG_STEPS
import com.korchagin.presentation.constants.THREE_STEPS
import com.korchagin.presentation.constants.TOMBSTONE
import com.korchagin.presentation.constants.TURTLE_TO_HANDSTAND
import com.korchagin.presentation.constants.UFO
import com.korchagin.presentation.constants.WEB
import com.korchagin.presentation.constants.WINDMILL
import com.korchagin.presentation.constants.WINDMILL_TO_HANDSTAND
import com.korchagin.presentation.constants.WOLF
import com.korchagin.presentation.models.ElementModel
import com.korchagin.presentation.models.Elements
import com.korchagin.presentation.models.PupilModel
import com.korchagin.presentation.models.getProgress
import com.korchagin.presentation.models.getRecord
import com.korchagin.presentation.models.setProgress
import com.korchagin.presentation.models.setRecord
import com.korchagin.presentation.viewModel.MainViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.korchagin.kmp.activity.battle.components.ProgressSlider
import org.korchagin.kmp.helper.setElementColor
import org.korchagin.kmp.helper.setElementTitle
import org.korchagin.kmp.theme.colors.LocalAppColors

import org.korchagin.kmp.uiElements.CustomProgressBar
import team.platforma.infoteam.theme.typography.FontWeights
import team.platforma.infoteam.theme.typography.Typography

@OptIn(KoinExperimentalAPI::class)
@ExperimentalFoundationApi
@Composable
fun PostSection(
    posts: List<Elements>,
    stateElement: List<ElementModel>,
    modifier: Modifier = Modifier,
    pupil: PupilModel,
    editMode: Boolean = false,
    footWork: Boolean = false,
    onElementClick: (ElementModel) -> Unit
) {
    val mainViewModel = koinViewModel<MainViewModel>()
    val scope = rememberCoroutineScope()
    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = 80.dp
        )
    ) {
        itemsIndexed(
            items = posts,
            key = { _, item -> item.title }
        ) { index, value ->
            var showShimmer by remember(value.title) {
                mutableStateOf(true)
            }
            //   var progress by remember { mutableStateOf(value.progress ?: 0f) }
            var progress by remember(pupil, value.title) {
                mutableStateOf(
                    pupil.getProgress(value.title)
                )
            }
            var record by remember(pupil, value.title) {
                mutableStateOf(
                    pupil.getRecord(value.title)
                )
            }

            val borderColor = setElementColor(value.title)

            val hasRecord = value.title in listOf(
                AIRBABY, DOUBLE, GRABMILL, SUPERMAN,
                TOMBSTONE, WINDMILL_TO_HANDSTAND,
                ONE_HAND, INVERT,
                BACKSPIN, HEADSPIN, WINDMILL, MUCHMILL,
                HALO, FLARE, WOLF, WEB, CRICKET,
                AIRFLARE, NINETYNINE, UFO,
                ELBOW_AIRFLARE, JACKHAMMER,
                PUSHUPS, HANDSTAND, HAND_WALK,
                HAND_JUMP, HAND_TOUCH_LEGS,
                HORIZONT, PRESS_TO_HANDSTAND,
                SIX_STEPS, FOUR_STEPS, THREE_STEPS,
                RUSSIAN_STEPS, SIX_TO_THREE_STEPS,
                SIX_TO_PRETZEL, SIX_TO_RUSSIAN_STEPS,
                THREE_ONE_LEG_STEPS, SIX_TO_COFFEE_STEPS,
                TURTLE_TO_HANDSTAND
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.96f),
                                borderColor.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = borderColor.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AsyncImage(
                    model = value.icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(78.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(
                            width = 4.dp,
                            color = Color.White,
                            shape = CircleShape
                        )
                        .border(
                            width = 2.dp,
                            color = borderColor,
                            shape = CircleShape
                        )
                        .clickable {
                            if (!footWork) {
                                scope.launch {
                                    mainViewModel.addElement(stateElement[index])
                                    mainViewModel.addElementRating(
                                        pupil.getProgress(stateElement[index].title).toInt()
                                    )
                                }
                                if (value.icon != LOCK) {
                                    onElementClick(stateElement[index])
                                }
                            }
                        },
                    onSuccess = { showShimmer = false },
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    // --- Название элемента --->
                    Text(
                        text = setElementTitle(value.title),
                        color = LocalAppColors.current.textDefault,
                        letterSpacing = 1.sp
                    )
                    // <--- Название элемента ---

                    if (!editMode) {
                        if (!footWork) {
                            Spacer(modifier = Modifier.height(5.dp))
                            CustomProgressBar(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .height(25.dp)
                                    .border(
                                        width = 2.dp,
                                        color = borderColor.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                Color.White.copy(alpha = 0.7f),
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.3f),
                                        borderColor.copy(alpha = 0.9f)
                                    )
                                ),
                                progress.toInt(),
                                true
                            )
                        }
                        if (value.icon == LOCK) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = value.block_description,
                                color = LocalAppColors.current.textDefault,
                                fontSize = 12.sp
                            )
                        }
                        if (value.record != 0) {
                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "Рекорд = $record",
                                style = Typography.textLg(
                                    FontWeights.SemiBold
                                )
                                    .copy(color = LocalAppColors.current.textDefault)
                            )
                        }
                    } else {
                        if (!footWork) {
                            Spacer(modifier = Modifier.height(5.dp))
                            ProgressSlider(progress.toInt(), { newProgress ->
                                progress = newProgress.toFloat()
                                mainViewModel.updateClickedPupil(
                                    pupil.setProgress(value.title, newProgress)
                                )
                            }, "")
                        }
                        if (hasRecord) {
                            Spacer(modifier = Modifier.height(5.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Рекорд = $record",
                                    style = Typography.textLg(
                                        FontWeights.SemiBold
                                    ).copy(color = LocalAppColors.current.textDefault)
                                )

                                ProgressSlider(record, { newRecord ->
                                    record = newRecord

                                    mainViewModel.updateClickedPupil(
                                        pupil.setRecord(value.title, newRecord)
                                    )
                                }, "")
                            }
                        }
                    }
                }


            }

            if (index < posts.size - 1) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(0.78f),
                        thickness = 1.dp,
                        color = LocalAppColors.current.textDefault.copy(alpha = 0.15f)
                    )
                }
            }
        }
    }
}
