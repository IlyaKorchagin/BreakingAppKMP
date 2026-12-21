package com.korchagin.data.repository.judjes

import com.korchagin.data.models.EventEntry
import com.korchagin.data.models.JudgeEntry
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first

class JudgeRepositoryImpl : JudgeRepository {

    private val judgesDB by lazy {
        Firebase.database.reference("Judges")
    }

    private val eventsDB by lazy {
        Firebase.database.reference("Events")
    }

    override fun getJudges(): Flow<List<JudgeEntry>> = channelFlow {
        judgesDB.valueEvents.collect { snapshot ->

            val judges = snapshot.children.mapNotNull { child ->
                try {
                    val judge = child.value<JudgeEntry>()
                    judge
                } catch (e: Exception) {
                    null
                }
            }

            send(judges)
        }
    }

    override suspend fun judgeRegister(
        judge: JudgeEntry,
        event: EventEntry
    ): Boolean {

        val nominationId = event.currentNominationId

        if (nominationId.isBlank()) return false

        val judgeKey = "judge_${judge.id}"

        val judgeRef = eventsDB.child(event.title)
            .child("nominationConfig")
            .child(nominationId)
            .child("judges")
            .child(judgeKey)

        val snapshot = judgeRef.valueEvents.first()

        if (snapshot.value != null) {
            return false
        }

        return try {
            judgeRef.setValue(true)
            true
        } catch (e: Exception) {
            println("Ошибка назначения судьи: ${e.message}")
            false
        }
    }

    override suspend fun judgeUnregister(
        judge: JudgeEntry,
        event: EventEntry
    ): Boolean {

        val nominationId = event.currentNominationId

        if (nominationId.isBlank()) return false

        val judgeKey = "judge_${judge.id}"

        val judgeRef = eventsDB.child(event.title)
            .child("nominationConfig")
            .child(nominationId)
            .child("judges")
            .child(judgeKey)

        val snapshot = judgeRef.valueEvents.first()

        if (snapshot.value == null) {
            println("Судья не назначен на эту номинацию")
            return false
        }

        return try {
            judgeRef.removeValue()
            true
        } catch (e: Exception) {
            println("Ошибка удаления судьи: ${e.message}")
            false
        }
    }
}