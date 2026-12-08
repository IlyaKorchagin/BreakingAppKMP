package com.korchagin.presentation.viewModel.controllers

import com.korchagin.domain_main.PupilUseCases
import com.korchagin.presentation.models.PupilModel
import com.korchagin.presentation.models.toPupilDomainModel
import com.korchagin.presentation.models.toPupilModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class PupilsController(
    private val pupilsUseCases: PupilUseCases,
    private val scope: CoroutineScope
) {
    private val _pupils =
        MutableStateFlow<List<PupilModel>>(emptyList())

    val pupils: StateFlow<List<PupilModel>> = _pupils.asStateFlow()

    private val _clickedPupil =
        MutableStateFlow<PupilModel?>(null)

    val clickedPupil: StateFlow<PupilModel?> =
        _clickedPupil.asStateFlow()

    fun updateClickedPupil(updatedPupil: PupilModel) {
        _clickedPupil.value = updatedPupil
    }

    fun setClickedPupil(pupil: PupilModel?) {
        _clickedPupil.value = pupil
    }

    fun loadPupils() {
        scope.launch {
            pupilsUseCases.getAllPupils.getAllPupils().collect { list ->
                _pupils.value = list
                    .map { it.toPupilModel() }
                    .sortedByDescending { it.rating }
            }
        }
    }

    var tmpPupils: List<PupilModel> = emptyList()

    private fun round2(value: Double): Double =
        (value * 100).roundToInt() / 100.0

    fun culcPupilRating() {
        val pupil = clickedPupil.value ?: return

        val stretchRating = round2(
            (pupil.twine + pupil.fold + pupil.butterfly + pupil.shoulders) / 4.0
        )

        val ofpRating = round2(
            (
                    pupil.angle + pupil.bridge + pupil.finger + pupil.handstand +
                            pupil.horizont + pupil.pushUps + pupil.pressUpHandstand +
                            pupil.sitUps + pupil.handJump + pupil.handWalk +
                            pupil.handTouchLegs + pupil.turtleToHandstand
                    ) / 12.0
        )

        val freezeRating = round2(
            (
                    pupil.babyfrezze * 0.5 +
                            pupil.turtlefrezze * 0.75 +
                            pupil.shoulderfrezze * 0.5 +
                            pupil.headfrezze * 0.5 +
                            pupil.headhollowbackfrezze * 0.75 +
                            pupil.hollowbackfrezze +
                            pupil.invertfrezze +
                            pupil.onehandfrezze +
                            pupil.chairfrezze +
                            pupil.elbowfrezze +
                            pupil.airBabyfrezze
                    ) / 9.0
        )

        val powerMoveRating = round2(
            (
                    pupil.airflare +
                            pupil.backspin * 0.2 +
                            pupil.cricket * 0.6 +
                            pupil.elbowairflare +
                            pupil.flare * 0.8 +
                            pupil.jackhammer * 0.8 +
                            pupil.halo * 0.8 +
                            pupil.headspin * 0.4 +
                            pupil.munchmill * 0.7 +
                            pupil.double * 0.8 +
                            pupil.grabmill * 0.7 +
                            pupil.superman * 0.7 +
                            pupil.tombstone * 0.8 +
                            pupil.windmillToHandstand +
                            pupil.ninetyNine +
                            pupil.swipes * 0.6 +
                            pupil.turtle * 0.4 +
                            pupil.ufo +
                            pupil.web * 0.5 +
                            pupil.windmill * 0.4 +
                            pupil.wolf * 0.8
                    ) / 14.0
        )

        val rating = round2(
            (
                    freezeRating +
                            ofpRating * 0.6 +
                            stretchRating * 0.4 +
                            powerMoveRating * 2
                    ) / 4.0
        )

        val updatedPupil = pupil.copy(
            strechingRating = stretchRating,
            ofpRating = ofpRating,
            freezeRating = freezeRating,
            powermoveRating = powerMoveRating,
            rating = rating
        )

        _clickedPupil.value = updatedPupil
        recalculateAllPositions(updatedPupil)
    }

    fun recalculateAllPositions(updatedPupil: PupilModel? = clickedPupil.value) {
        // Сохраняем исходный список для последующего сравнения перед записью.
        tmpPupils = _pupils.value.toList()

        val allPupils = _pupils.value.toMutableList()

        updatedPupil?.let { updated ->
            val index = allPupils.indexOfFirst { it.id == updated.id }

            if (index >= 0) {
                allPupils[index] = updated
            } else {
                allPupils.add(updated)
            }
        }

        val updatedList = allPupils
            .sortedByDescending { it.rating }
            .mapIndexed { index, pupil ->
                pupil.copy(newPosition = index + 1)
            }

        _pupils.value = updatedList

        // Синхронизируем выбранную модель с копией из списка,
        // включая пересчитанную newPosition.
        _clickedPupil.value = updatedPupil
            ?.let { selected -> updatedList.firstOrNull { it.id == selected.id } }
    }

    fun updatePositionsAndSave() {
        val selected = clickedPupil.value
        println("SAVE: clicked pupil = ${selected?.id}, progress = ${selected?.airBabyfrezze}")

        val selectedId = selected?.id ?: return

        culcPupilRating()

        val changedUsers = _pupils.value.filter { pupil ->
            pupil.id == selectedId ||
                    pupil.newPosition != pupil.currentPosition
        }

        println("SAVE: users to save = ${changedUsers.map { it.id }}")

        if (changedUsers.isEmpty()) return

        scope.launch {
            try {
                pupilsUseCases.savePupil.savePupil(
                    changedUsers.map { it.toPupilDomainModel() }
                )
                println("SAVE: request completed")
            } catch (e: Exception) {
                println("SAVE: failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}