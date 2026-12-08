package org.korchagin.kmp.activity.userMain.ranking

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import com.korchagin.presentation.models.PupilModel

@Composable
fun RankingTable(
    selected: String,
    pupils: List<PupilModel>,
    onPupilClick: (PupilModel) -> Unit,
    listState: LazyListState,
    valueProvider: (PupilModel, String) -> Int,
    valueTitle: String,
    maxValue: Int,
    checkedState: Boolean
) {
    if (checkedState) {
        NewRatingTable(
            selected = selected,
            ratingList = pupils,
            onPupilClick = onPupilClick,
            listState = listState,
            valueProvider = valueProvider,
            maxValue = maxValue
        )
    } else {
        RatingTable(
            selected = selected,
            pupilsList = pupils,
            onPupilClick = onPupilClick,
            listState = listState,
            valueProvider = valueProvider,
            valueTitle = valueTitle
        )
    }
}
