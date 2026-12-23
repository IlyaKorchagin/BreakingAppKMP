package com.korchagin.presentation.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korchagin.domain_main.AdditionalUseCases
import com.korchagin.domain_main.BattleUseCases
import com.korchagin.domain_main.ElementUseCases
import com.korchagin.domain_main.EventUseCases
import com.korchagin.domain_main.JudgeUseCases
import com.korchagin.domain_main.PupilUseCases
import com.korchagin.domain_main.SelectionUseCases
import com.korchagin.module_common.Rounds
import com.korchagin.presentation.models.BboyModel
import com.korchagin.presentation.models.CoachModel
import com.korchagin.presentation.models.ElementModel
import com.korchagin.presentation.models.HomeUiState
import com.korchagin.presentation.models.JudgeModel
import com.korchagin.presentation.models.JudgeResult
import com.korchagin.presentation.models.PupilModel
import com.korchagin.presentation.models.battle.BattlePair
import com.korchagin.presentation.models.battle.BattleResult
import com.korchagin.presentation.models.battle.EventModel
import com.korchagin.presentation.models.battle.EventParticipants
import com.korchagin.presentation.models.battle.toEventDomainModel
import com.korchagin.presentation.models.battle.toEventParticipantsDomain
import com.korchagin.presentation.models.toCoachModel
import com.korchagin.presentation.models.toJudgeDomainModel
import com.korchagin.presentation.notifications.FcmTokenProvider
import com.korchagin.presentation.viewModel.controllers.BattleController
import com.korchagin.presentation.viewModel.controllers.BboysController
import com.korchagin.presentation.viewModel.controllers.ElementsController
import com.korchagin.presentation.viewModel.controllers.EventsController
import com.korchagin.presentation.viewModel.controllers.JudgesController
import com.korchagin.presentation.viewModel.controllers.PupilsController
import com.korchagin.presentation.viewModel.controllers.SelectionController
import com.korchagin.presentation.viewModel.coordinators.BattleCoordinator
import com.korchagin.presentation.viewModel.coordinators.EventRegistrationCoordinator
import com.korchagin.presentation.viewModel.coordinators.JudgeCoordinator
import com.korchagin.presentation.viewModel.coordinators.UserProfileCoordinator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val elementUseCases: ElementUseCases,
    private val judgesUseCases: JudgeUseCases,
    private val pupilUseCases: PupilUseCases,
    private val eventsUseCases: EventUseCases,
    private val selectionUseCases: SelectionUseCases,
    private val battleUseCases: BattleUseCases,
    private val additionalUseCases: AdditionalUseCases,
    private val fcmTokenProvider: FcmTokenProvider,
) : ViewModel() {

    // --- Ученики, судьи и элементы ---

    private val pupilsController = PupilsController(
        pupilsUseCases = pupilUseCases,
        scope = viewModelScope
    )

    val pupils = pupilsController.pupils
    val clickedPupil = pupilsController.clickedPupil

    private val userProfileCoordinator =
        UserProfileCoordinator(
            pupilUseCases = pupilUseCases,
            additionalUseCases = additionalUseCases,
            fcmTokenProvider = fcmTokenProvider,
            scope = viewModelScope
        )

    val currentPupil =
        userProfileCoordinator.currentPupil

    fun loadCurrentUser(currentUser: String) {
        userProfileCoordinator.loadCurrentUser(currentUser)
    }


    private val eventRegistrationCoordinator =
        EventRegistrationCoordinator(
            eventsUseCases = eventsUseCases,
            judgesUseCases = judgesUseCases,
            currentPupil = currentPupil,
            scope = viewModelScope
        )


    fun updateClickedPupil(pupil: PupilModel) {
        pupilsController.updateClickedPupil(pupil)
    }

    fun setClickedPupil(pupil: PupilModel?) {
        pupilsController.setClickedPupil(pupil)
    }

    fun updatePositionsAndSave() {
        pupilsController.updatePositionsAndSave()
    }

    private val _coaches = MutableStateFlow<List<CoachModel>>(emptyList())
    val coaches: StateFlow<List<CoachModel>> = _coaches

    private val judgesController = JudgesController(
        judgeUseCases = judgesUseCases,
        scope = viewModelScope
    )

    val judges = judgesController.judges

    private val judgeCoordinator = JudgeCoordinator(
        judges = judges
    )

    val selectedJudge = judgeCoordinator.selectedJudge

    fun setJudge(judge: JudgeModel?) {
        judgeCoordinator.setJudge(judge)
    }

    private val elementsController = ElementsController(
        elementUseCases = elementUseCases,
        scope = viewModelScope
    )

    val freezeElements = elementsController.freezeElements
    val powerElements = elementsController.powerElements
    val ofpElements = elementsController.ofpElements
    val stretchElements = elementsController.stretchElements
    val footWorkElements = elementsController.footWorkElements


    fun loadCoachesList() {
        viewModelScope.launch {
            println("COACHES: start loading")

            try {
                additionalUseCases.getCoaches.getCoaches()
                    .collect { coachesList ->

                        println("COACHES DB: $coachesList")

                        _coaches.value = coachesList.map {
                            it.toCoachModel()
                        }

                        println("COACHES UI: ${_coaches.value}")
                    }
            } catch (e: Exception) {
                println("COACHES ERROR: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    // --- Зал славы ---

    private val bboysController = BboysController(
        additionalUseCases = additionalUseCases,
        scope = viewModelScope
    )

    val bboysList = bboysController.bboysList

    var bboy by mutableStateOf(BboyModel())
        private set

    fun addBboy(bboy: BboyModel) {
        this.bboy = bboy
    }

    // --- События и отбор участников ---

    private val eventsController = EventsController(
        eventsUseCase = eventsUseCases,
        scope = viewModelScope
    )

    val events = eventsController.events

    private val _currentEventId = MutableStateFlow<String?>(null)
    val currentEventId = _currentEventId.asStateFlow()

    private val selectionController = SelectionController(
        selectionUseCase = selectionUseCases,
        eventsController = eventsController,
        currentEventId = currentEventId,
        selectedJudge = selectedJudge,
        scope = viewModelScope
    )

    val currentEventParticipants =
        selectionController.currentEventParticipants

    val currentEvent =
        selectionController.currentEvent

    val currentSelectionGroup =
        selectionController.currentSelectionGroup

    val allSelectionGroups =
        selectionController.allSelectionGroups

    val isLastSelectionGroup =
        selectionController.isLastSelectionGroup

    val isSelectionComplete =
        selectionController.isSelectionComplete

    val isCurrentSelectionGroupComplete =
        selectionController.isCurrentSelectionGroupComplete

    fun setSelectionPoints(participantId: String, point: Float) =
        selectionController.setSelectionPoints(participantId, point)

    fun nextSelectionGroup() =
        selectionController.nextSelectionGroup()

    suspend fun sendSelectionResult() =
        selectionController.sendSelectionResult()

    fun setCurrentEvent(eventId: String) {
        _currentEventId.value = eventId
    }

    // --- Состояние и координатор баттлов ---

    private val battleController = BattleController(
        currentEvent = currentEvent
    )

    private val battleCoordinator = BattleCoordinator(
        battleController = battleController,
        eventsController = eventsController,
        battleUseCases = battleUseCases,
        currentEvent = currentEvent,
        currentEventId = _currentEventId,
        scope = viewModelScope,

        createProtocol = { event ->

            battleUseCases.setBattleProtocol.sendBattleProtocol(
                event.participants.values.map {
                    it.toEventParticipantsDomain()
                },
                event.toEventDomainModel(),
                judges.value.map {
                    it.toJudgeDomainModel()
                }
            )
        },

        saveProtocolUrl = { event, protocolUrl ->

            eventsUseCases.setProtocolUrl.setProtocol(
                eventId = event.id,
                nominationId = event.currentNominationId,
                protocolUrl = protocolUrl
            )
        }
    )

    val tieBreakParticipants = battleController.tieBreakParticipants
    val tieBreakSlots = battleController.tieBreakSlots

    val currentBattleRound = battleController.currentBattleRound
    val currentRoundPairs = battleController.currentRoundPairs

    val currentRound = battleController.currentRound
    val currentPairIndex = battleController.currentPairIndex

    val winner = battleController.winner

    val isFullBattleRoundComplete =
        battleController.isFullBattleRoundComplete

    val isCurrentBattleComplete =
        battleController.isCurrentBattleComplete

    // --- Судьи и результаты голосования ---

    // --- Судьи и результаты голосования ---

    fun getJudgeResults(
        pair: BattlePair,
        event: EventModel,
        round: Rounds,
        danceRound: Int
    ): List<JudgeResult> {
        return judgeCoordinator.getJudgeResults(
            pair = pair,
            event = event,
            round = round,
            danceRound = danceRound
        )
    }

    val currentPairIndexForUser: Flow<Int> =
        currentEvent
            .map { event ->
                event?.currentPairIndex ?: 0
            }

    // --- Управление танцевальными раундами ---

    suspend fun setCurrentBattleRound(danceRound: Int) {
        battleCoordinator.setCurrentBattleRound(danceRound)
    }

    // --- Сохранение результатов баттла ---

    fun addBattleResult(result: BattleResult) {

        val judgeId = selectedJudge.value?.id
            ?.removePrefix("judge_")
            ?: return

        val eventId = _currentEventId.value ?: return

        val event = events.value.firstOrNull { it.id == eventId }
            ?: return

        if (!judgeCoordinator.isJudgeAssigned(event, judgeId)) {
            println(
                "ERROR: JUDGE $judgeId IS NOT ASSIGNED TO NOMINATION ${event.currentNominationId}"
            )
            return
        }

        battleCoordinator.addBattleResult(
            result = result,
            judgeId = judgeId
        )
    }

    // --- Переход к следующей паре и раунду ---

    fun nextPair() {
        battleCoordinator.nextPair()
    }

    fun startFirstRound(
        participants: List<EventParticipants>,
        preQualifiedParticipants: List<EventParticipants>? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        battleCoordinator.startFirstRound(
            participants = participants,
            preQualifiedParticipants = preQualifiedParticipants,
            onSuccess = onSuccess
        )
    }

    val currentRoundFlow: Flow<Rounds?> =
        combine(
            eventsController.events,
            _currentEventId
        ) { events, eventId ->

            val event = events.firstOrNull { it.id == eventId }

            event?.currentRound
                ?.let { roundName ->
                    Rounds.entries.firstOrNull { it.name == roundName }
                }
        }.distinctUntilChanged()

    fun buildNextRound() {
        battleCoordinator.buildNextRound(
            onFinish = ::finishEvent
        )
    }

    // --- Тай-брейк отбора ---

    suspend fun setTieBreakScore(
        userId: String,
        score: Int
    ): Boolean {
        val judgeId = selectedJudge.value?.id
            ?.removePrefix("judge_")
            ?: return false

        val event = currentEvent.first() ?: return false

        if (!judgeCoordinator.isJudgeAssigned(event, judgeId)) {
            println("ERROR: JUDGE $judgeId IS NOT ASSIGNED TO CURRENT NOMINATION")
            return false
        }

        return battleCoordinator.setTieBreakScore(
            userId = userId,
            score = score,
            judgeId = judgeId
        )
    }

    fun finishTieBreak(onSuccess: () -> Unit) {
        battleCoordinator.finishTieBreak(onSuccess)
    }

    // --- Завершение турнира и формирование протокола ---

    fun finishEvent(
        firstPlace: EventParticipants,
        secondPlace: EventParticipants
    ) {
        battleCoordinator.finishEvent(
            firstPlace = firstPlace,
            secondPlace = secondPlace
        )
    }

    // --- Состояние интерфейса ---
    var elementTabPosition by mutableStateOf(0)

    var element by mutableStateOf(ElementModel())
        private set

    var elementRating by mutableStateOf(0)
        private set

    var checkedState by mutableStateOf(true)
        private set

    fun changeCheckedState() {
        checkedState = !checkedState
    }

    fun addElement(currentElement: ElementModel) {
        element = currentElement
    }

    fun addElementRating(rating: Int) {
        elementRating = rating
    }

    fun uploadNewUserAvatar(
        authUid: String,
        bytes: ByteArray
    ) {
        userProfileCoordinator.uploadNewUserAvatar(
            authUid = authUid,
            bytes = bytes
        )
    }

    // --- Инициализация ---

    private val mainDataController = MainDataController(
        pupilsController,
        eventsController,
        elementsController,
        bboysController,
        judgesController
    )

    init {
        loadData()
        loadCoachesList()
        battleCoordinator.observeBattleState()
    }

    // --- Регистрация на события ---

    fun registerToEvent(event: EventModel) {
        eventRegistrationCoordinator.registerToEvent(event)
    }

    fun unregisterToEvent(event: EventModel) {
        eventRegistrationCoordinator.unregisterToEvent(event)
    }

    fun registerJudgeToEvent(
        event: EventModel,
        judge: JudgeModel
    ) {
        eventRegistrationCoordinator.registerJudgeToEvent(
            event = event,
            judge = judge
        )
    }

    fun unregisterJudgeFromEvent(
        event: EventModel,
        judge: JudgeModel
    ) {
        eventRegistrationCoordinator.unregisterJudgeFromEvent(
            event = event,
            judge = judge
        )
    }

    // --- FCM и загрузка данных ---

    suspend fun saveCurrentFcmToken(authUid: String) {
        userProfileCoordinator.saveCurrentFcmToken(authUid)
    }

    val homeUiState = combine(
        combine(
            currentPupil,
            freezeElements,
            powerElements
        ) { pupil, freezes, powerMoves ->
            Triple(pupil, freezes, powerMoves)
        },
        combine(
            ofpElements,
            stretchElements,
            footWorkElements
        ) { ofp, stretch, footWork ->
            Triple(ofp, stretch, footWork)
        }
    ) { first, second ->

        val (pupil, freezes, powerMoves) = first
        val (ofp, stretch, footWork) = second

        if (
            pupil != null &&
            freezes != null &&
            powerMoves != null &&
            ofp != null &&
            stretch != null &&
            footWork != null
        ) {
            HomeUiState.Content(
                pupil = pupil,
                freezes = freezes,
                powerMoves = powerMoves,
                ofp = ofp,
                stretch = stretch,
                footWork = footWork
            )
        } else {
            HomeUiState.Loading
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState.Loading
    )

    private var isDataLoadingStarted = false

    fun loadData() {
        if (isDataLoadingStarted) return

        println("loadData")
        isDataLoadingStarted = true

        mainDataController.loadData()
    }
}
