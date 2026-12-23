package com.korchagin.presentation.viewModel.coordinators

import com.korchagin.domain_main.AdditionalUseCases
import com.korchagin.domain_main.PupilUseCases
import com.korchagin.presentation.models.PupilModel
import com.korchagin.presentation.models.toPupilModel
import com.korchagin.presentation.notifications.FcmTokenProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserProfileCoordinator(
    private val pupilUseCases: PupilUseCases,
    private val additionalUseCases: AdditionalUseCases,
    private val fcmTokenProvider: FcmTokenProvider,
    private val scope: CoroutineScope
) {

    private val _currentPupil = MutableStateFlow<PupilModel?>(null)

    val currentPupil: StateFlow<PupilModel?> =
        _currentPupil

    fun loadCurrentUser(currentUser: String) {
        scope.launch {
            pupilUseCases.getPupilById
                .getAllPupils(currentUser)
                .collect {
                    _currentPupil.value = it.toPupilModel()
                }
        }
    }

    private val _userAvatarOnLoading =
        MutableStateFlow(false)

    val userAvatarOnLoading =
        _userAvatarOnLoading.asStateFlow()

    fun uploadNewUserAvatar(
        authUid: String,
        bytes: ByteArray
    ) {
        scope.launch {
            _userAvatarOnLoading.value = true

            try {
                pupilUseCases.uploadAvatar(
                    authUid = authUid,
                    image = bytes
                ).onSuccess { _, _ ->
                    println("Avatar uploaded successfully")
                }.onFail { _, _ ->
                    println("Avatar upload failed")
                }.onException { _, _ ->
                    println("Avatar upload exception")
                }
            } finally {
                _userAvatarOnLoading.value = false
            }
        }
    }

    suspend fun saveCurrentFcmToken(authUid: String) {
        try {
            println("FCM_DEBUG: requesting token")

            val token = fcmTokenProvider.getToken()

            println("FCM_DEBUG: token received")

            if (token != null) {
                additionalUseCases.saveFcmToken(
                    authUid = authUid,
                    token = token
                )
            }

            println("FCM_DEBUG: token saved successfully")
        } catch (e: Exception) {
            println("FCM_DEBUG: failed to save token: ${e.message}")
            throw e
        }
    }
}