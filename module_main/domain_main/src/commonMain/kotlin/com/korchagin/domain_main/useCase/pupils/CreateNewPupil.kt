package com.korchagin.domain_main.useCase.pupils

import com.korchagin.data.repository.pupils.PupilRepository
import com.korchagin.module_common.Gender


class CreateNewPupil(private val repository: PupilRepository) {
    suspend fun createNewPupil(email: String, name: String, coach: List<String>, born: String, gender: Gender, authUid: String) = repository.createNewPupil(email, name, born, gender,coach,  authUid)
}