package com.korchagin.domain_main.useCase.events

import com.korchagin.data.repository.events.EventRepository


class SetProtocolUrl(private val repository: EventRepository) {
    suspend fun setProtocol(eventId: String, nominationId: String, protocolUrl: String) =
        repository.setProtocolUrl(eventId, nominationId, protocolUrl)
}