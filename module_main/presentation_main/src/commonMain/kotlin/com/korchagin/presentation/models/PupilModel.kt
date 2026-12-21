package com.korchagin.presentation.models

import androidx.compose.runtime.Immutable
import com.korchagin.domain_main.models.PupilDomainModel
import com.korchagin.module_common.Gender
import com.korchagin.presentation.constants.AIRBABY
import com.korchagin.presentation.constants.AIRFLARE
import com.korchagin.presentation.constants.ANGLE
import com.korchagin.presentation.constants.BABY
import com.korchagin.presentation.constants.BACKSPIN
import com.korchagin.presentation.constants.BRIDGE
import com.korchagin.presentation.constants.BUTTERFLY
import com.korchagin.presentation.constants.CHAIR
import com.korchagin.presentation.constants.CRICKET
import com.korchagin.presentation.constants.DOUBLE
import com.korchagin.presentation.constants.ELBOW
import com.korchagin.presentation.constants.ELBOW_AIRFLARE
import com.korchagin.presentation.constants.FINGERS
import com.korchagin.presentation.constants.FLARE
import com.korchagin.presentation.constants.FOLD
import com.korchagin.presentation.constants.FOUR_STEPS
import com.korchagin.presentation.constants.GRABMILL
import com.korchagin.presentation.constants.HALO
import com.korchagin.presentation.constants.HANDSTAND
import com.korchagin.presentation.constants.HAND_JUMP
import com.korchagin.presentation.constants.HAND_TOUCH_LEGS
import com.korchagin.presentation.constants.HAND_WALK
import com.korchagin.presentation.constants.HEAD
import com.korchagin.presentation.constants.HEADSPIN
import com.korchagin.presentation.constants.HEAD_HOLLOWBACK
import com.korchagin.presentation.constants.HOLLOWBACK
import com.korchagin.presentation.constants.HORIZONT
import com.korchagin.presentation.constants.INVERT
import com.korchagin.presentation.constants.JACKHAMMER
import com.korchagin.presentation.constants.MUCHMILL
import com.korchagin.presentation.constants.NINETYNINE
import com.korchagin.presentation.constants.ONE_HAND
import com.korchagin.presentation.constants.PRESS_TO_HANDSTAND
import com.korchagin.presentation.constants.PUSHUPS
import com.korchagin.presentation.constants.RATING
import com.korchagin.presentation.constants.RUSSIAN_STEPS
import com.korchagin.presentation.constants.SHOULDER
import com.korchagin.presentation.constants.SHOULDERS
import com.korchagin.presentation.constants.SITUPS
import com.korchagin.presentation.constants.SIX_STEPS
import com.korchagin.presentation.constants.SIX_TO_COFFEE_STEPS
import com.korchagin.presentation.constants.SIX_TO_PRETZEL
import com.korchagin.presentation.constants.SIX_TO_RUSSIAN_STEPS
import com.korchagin.presentation.constants.SIX_TO_THREE_STEPS
import com.korchagin.presentation.constants.SUPERMAN
import com.korchagin.presentation.constants.SWIPES
import com.korchagin.presentation.constants.THREE_ONE_LEG_STEPS
import com.korchagin.presentation.constants.THREE_STEPS
import com.korchagin.presentation.constants.TOMBSTONE
import com.korchagin.presentation.constants.TURTLE
import com.korchagin.presentation.constants.TURTLEMOVE
import com.korchagin.presentation.constants.TURTLE_TO_HANDSTAND
import com.korchagin.presentation.constants.TWINE
import com.korchagin.presentation.constants.UFO
import com.korchagin.presentation.constants.WEB
import com.korchagin.presentation.constants.WINDMILL
import com.korchagin.presentation.constants.WINDMILL_TO_HANDSTAND
import com.korchagin.presentation.constants.WOLF

@Immutable
data class PupilModel(

    //---------> Personal information ---------->
    val id: String,
    val name: String,
    val nick: String,
    val email: String,
    val avatar: String,
    val authUid: String,
    val born: String,
    val gender: Gender,
    val breakingStart: String,
    val country: String,
    val coach: String,
    val city: String,
    val video: String,
    val videoRutube: String,
    val role: String,
    val status: Int,
    /*
        0 - не указан;
        1 - дети до 7 лет;
        2 - начинающие;
        3 - второгодки
        4 - продолжающие;
        5 - kidsPro;
        6 - преподаватель
    */

    val subscription: Int,
    /* ? = 0,
        5 - 1 месяц;
        2 - 3 месяца;
        3 - 5 месяцев;
        4 - 10 месяцев;
        10 - без ограничений
    */

    val subscriptionDay: Int,
    val subscriptionMonth: Int,
    val subscriptionYear: Int,

    val currentTask: String,
    val currentTaskProgress: Int,

    val roundsList: String,

    //<--------- Personal information <----------


    //---------> Rating ---------->

    val rating: Double,
    val freezeRating: Double,
    val powermoveRating: Double,
    val ofpRating: Double,
    val strechingRating: Double,
    val battleRating: Double,
    val battleCurPosition: Int,
    val battleNewPosition: Int,
    val newPosition: Int,
    val currentPosition: Int,

    //<--------- Rating <----------

    //---------> FREZZE ---------->

    val airBabyfrezze: Int,
    val airBabyfrezzeRecord: Int,
    val babyfrezze: Int,
    val chairfrezze: Int,
    val elbowfrezze: Int,
    val headfrezze: Int,
    val headhollowbackfrezze: Int,
    val hollowbackfrezze: Int,
    val invertfrezze: Int,
    val invertfrezzeRecord: Int,
    val onehandfrezze: Int,
    val onehandfrezzeRecord: Int,
    val shoulderfrezze: Int,
    val turtlefrezze: Int,

    //<--------- FREZZE <----------

    //-------> POWER MOVE ------------->

    val airflare: Int,
    val airflareRecord: Int,
    val backspin: Int,
    val backspinRecord: Int,
    val cricket: Int,
    val cricketRecord: Int,
    val double: Int,
    val doubleRecord: Int,
    val elbowairflare: Int,
    val elbowairflareRecord: Int,
    val flare: Int,
    val flareRecord: Int,
    val grabmill: Int,
    val grabmillRecord: Int,
    val jackhammer: Int,
    val jackhammerRecord: Int,
    val halo: Int,
    val haloRecord: Int,
    val headspin: Int,
    val headspinRecord: Int,
    val munchmill: Int,
    val munchmillRecord: Int,
    val ninetyNine: Int,
    val ninetyNineRecord: Int,
    val superman: Int,
    val supermanRecord: Int,
    val swipes: Int,
    val tombstone: Int,
    val tombstoneRecord: Int,
    val turtle: Int,
    val ufo: Int,
    val ufoRecord: Int,
    val web: Int,
    val webRecord: Int,
    val windmill: Int,
    val windmillRecord: Int,
    val windmillToHandstand: Int,
    val windmillToHandstandRecord: Int,
    val wolf: Int,
    val wolfRecord: Int,


    //<-------- POWER MOVE <-------------

    //-----------> OFP ------------->

    val angle: Int,
    val bridge: Int,
    val finger: Int,
    val handstand: Int,
    val handstandRecord: Int,
    val handJump: Int,
    val handJumpRecord: Int,
    val handTouchLegs: Int,
    val handTouchLegsRecord: Int,
    val handWalk: Int,
    val handWalkRecord: Int,
    val horizont: Int,
    val horizontRecord: Int,
    val pushUps: Int,
    val pushUpsRecord: Int,
    val sitUps: Int,
    val pressUpHandstand: Int,
    val pressUpHandstandRecord: Int,
    val turtleToHandstand: Int,

    //<----------- OFP <-------------

    //--------> stretching ------------>

    val butterfly: Int,
    val fold: Int,
    val shoulders: Int,
    val twine: Int,

    //<-------- stretching <-------------

    //--------> records ------------>

    val recordSixSteps: Int,
    val recordFourSteps: Int,
    val recordThreeSteps: Int,
    val recordRussianSteps: Int,
    val recordSixToThreeSteps: Int,
    val recordSixToPretzel: Int,
    val recordSixToRussianSteps: Int,
    val recordThreeOneLegSteps: Int,
    val recordSixToCoffeeSteps: Int,
    val recordTurtleToHandstand: Int

    //<-------- records <-------------
)

fun PupilDomainModel.toPupilModel() = PupilModel(
    id = id,
    name = name,
    nick = nick,
    email = email,
    avatar = avatar,
    authUid = authUid,
    born = born,
    gender = gender,
    breakingStart = breakingStart,
    country = country,
    coach = coach,
    city = city,
    video = video,
    videoRutube = videoRutube,
    role = role,
    status = status,

    subscription = subscription,
    subscriptionDay = subscriptionDay,
    subscriptionMonth = subscriptionMonth,
    subscriptionYear = subscriptionYear,

    currentTask = currentTask,
    currentTaskProgress = currentTaskProgress,

    roundsList = roundsList,

    rating = rating,
    freezeRating = freezeRating,
    powermoveRating = powermoveRating,
    ofpRating = ofpRating,
    strechingRating = strechingRating,
    battleRating = battleRating,
    battleCurPosition = battleCurPosition,
    battleNewPosition = battleNewPosition,
    newPosition = newPosition,
    currentPosition = currentPosition,

    airBabyfrezze = airBabyfrezze,
    airBabyfrezzeRecord = airBabyfrezzeRecord,
    babyfrezze = babyfrezze,
    chairfrezze = chairfrezze,
    elbowfrezze = elbowfrezze,
    headfrezze = headfrezze,
    headhollowbackfrezze = headhollowbackfrezze,
    hollowbackfrezze = hollowbackfrezze,
    invertfrezze = invertfrezze,
    invertfrezzeRecord = invertfrezzeRecord,
    onehandfrezze = onehandfrezze,
    onehandfrezzeRecord = onehandfrezzeRecord,
    shoulderfrezze = shoulderfrezze,
    turtlefrezze = turtlefrezze,

    airflare = airflare,
    airflareRecord = airflareRecord,
    backspin = backspin,
    backspinRecord = backspinRecord,
    cricket = cricket,
    cricketRecord = cricketRecord,
    double = double,
    doubleRecord = doubleRecord,
    elbowairflare = elbowairflare,
    elbowairflareRecord = elbowairflareRecord,
    flare = flare,
    flareRecord = flareRecord,
    grabmill = grabmill,
    grabmillRecord = grabmillRecord,
    jackhammer = jackhammer,
    jackhammerRecord = jackhammerRecord,
    halo = halo,
    haloRecord = haloRecord,
    headspin = headspin,
    headspinRecord = headspinRecord,
    munchmill = munchmill,
    munchmillRecord = munchmillRecord,
    ninetyNine = ninetyNine,
    ninetyNineRecord = ninetyNineRecord,
    superman = superman,
    supermanRecord = supermanRecord,
    swipes = swipes,
    tombstone = tombstone,
    tombstoneRecord = tombstoneRecord,
    turtle = turtle,
    ufo = ufo,
    ufoRecord = ufoRecord,
    web = web,
    webRecord = webRecord,
    windmill = windmill,
    windmillRecord = windmillRecord,
    windmillToHandstand = windmillToHandstand,
    windmillToHandstandRecord = windmillToHandstandRecord,
    wolf = wolf,
    wolfRecord = wolfRecord,

    angle = angle,
    bridge = bridge,
    finger = finger,
    handstand = handstand,
    handstandRecord = handstandRecord,
    handJump = handJump,
    handJumpRecord = handJumpRecord,
    handTouchLegs = handTouchLegs,
    handTouchLegsRecord = handTouchLegsRecord,
    handWalk = handWalk,
    handWalkRecord = handWalkRecord,
    horizont = horizont,
    horizontRecord = horizontRecord,
    pushUps = pushups,
    pushUpsRecord = pushupsRecord,
    sitUps = sit_ups,
    pressUpHandstand = pressUpHandstand,
    pressUpHandstandRecord = pressUpHandstandRecord,
    turtleToHandstand = turtleToHandstand,

    butterfly = butterfly,
    fold = fold,
    shoulders = shoulders,
    twine = twine,

    recordFourSteps = recordFourSteps,
    recordSixSteps = recordSixSteps,
    recordThreeSteps = recordThreeSteps,
    recordRussianSteps = recordRussianSteps,
    recordSixToThreeSteps = recordSixToThreeSteps,
    recordSixToPretzel = recordSixToPretzel,
    recordSixToRussianSteps = recordSixToRussianSteps,
    recordThreeOneLegSteps = recordThreeOneLegSteps,
    recordSixToCoffeeSteps = recordSixToCoffeeSteps,
    recordTurtleToHandstand = recordTurtleToHandstand
)

fun PupilModel.toPupilDomainModel() = PupilDomainModel(
    id = id,
    name = name,
    nick = nick,
    email = email,
    avatar = avatar,
    authUid = authUid,
    born = born,
    gender = gender,
    breakingStart = breakingStart,
    coach = coach,
    country = country,
    city = city,
    video = video,
    videoRutube = videoRutube,
    role = role,
    status = status,

    subscription = subscription,
    subscriptionDay = subscriptionDay,
    subscriptionMonth = subscriptionMonth,
    subscriptionYear = subscriptionYear,

    currentTask = currentTask,
    currentTaskProgress = currentTaskProgress,

    roundsList = roundsList,

    rating = rating,
    freezeRating = freezeRating,
    powermoveRating = powermoveRating,
    ofpRating = ofpRating,
    strechingRating = strechingRating,
    battleRating = battleRating,
    battleCurPosition = battleCurPosition,
    battleNewPosition = battleNewPosition,
    newPosition = newPosition,
    currentPosition = currentPosition,

    airBabyfrezze = airBabyfrezze,
    airBabyfrezzeRecord = airBabyfrezzeRecord,
    babyfrezze = babyfrezze,
    chairfrezze = chairfrezze,
    elbowfrezze = elbowfrezze,
    headfrezze = headfrezze,
    headhollowbackfrezze = headhollowbackfrezze,
    hollowbackfrezze = hollowbackfrezze,
    invertfrezze = invertfrezze,
    invertfrezzeRecord = invertfrezzeRecord,
    onehandfrezze = onehandfrezze,
    onehandfrezzeRecord = onehandfrezzeRecord,
    shoulderfrezze = shoulderfrezze,
    turtlefrezze = turtlefrezze,

    airflare = airflare,
    airflareRecord = airflareRecord,
    backspin = backspin,
    backspinRecord = backspinRecord,
    cricket = cricket,
    cricketRecord = cricketRecord,
    double = double,
    doubleRecord = doubleRecord,
    elbowairflare = elbowairflare,
    elbowairflareRecord = elbowairflareRecord,
    flare = flare,
    flareRecord = flareRecord,
    grabmill = grabmill,
    grabmillRecord = grabmillRecord,
    jackhammer = jackhammer,
    jackhammerRecord = jackhammerRecord,
    halo = halo,
    haloRecord = haloRecord,
    headspin = headspin,
    headspinRecord = headspinRecord,
    munchmill = munchmill,
    munchmillRecord = munchmillRecord,
    ninetyNine = ninetyNine,
    ninetyNineRecord = ninetyNineRecord,
    superman = superman,
    supermanRecord = supermanRecord,
    swipes = swipes,
    tombstone = tombstone,
    tombstoneRecord = tombstoneRecord,
    turtle = turtle,
    ufo = ufo,
    ufoRecord = ufoRecord,
    web = web,
    webRecord = webRecord,
    windmill = windmill,
    windmillRecord = windmillRecord,
    windmillToHandstand = windmillToHandstand,
    windmillToHandstandRecord = windmillToHandstandRecord,
    wolf = wolf,
    wolfRecord = wolfRecord,

    angle = angle,
    bridge = bridge,
    finger = finger,
    handstand = handstand,
    handstandRecord = handstandRecord,
    handJump = handJump,
    handJumpRecord = handJumpRecord,
    handTouchLegs = handTouchLegs,
    handTouchLegsRecord = handTouchLegsRecord,
    handWalk = handWalk,
    handWalkRecord = handWalkRecord,
    horizont = horizont,
    horizontRecord = horizontRecord,
    pushups = pushUps,
    pushupsRecord = pushUpsRecord,
    sit_ups = sitUps,
    pressUpHandstand = pressUpHandstand,
    pressUpHandstandRecord = pressUpHandstandRecord,
    turtleToHandstand = turtleToHandstand,
    butterfly = butterfly,
    fold = fold,
    shoulders = shoulders,
    twine = twine,

    recordFourSteps = recordFourSteps,
    recordSixSteps = recordSixSteps,
    recordThreeSteps = recordThreeSteps,
    recordRussianSteps = recordRussianSteps,
    recordSixToThreeSteps = recordSixToThreeSteps,
    recordSixToPretzel = recordSixToPretzel,
    recordSixToRussianSteps = recordSixToRussianSteps,
    recordThreeOneLegSteps = recordThreeOneLegSteps,
    recordSixToCoffeeSteps = recordSixToCoffeeSteps,
    recordTurtleToHandstand = recordTurtleToHandstand
)

fun PupilModel.getProgress(elementTitle: String): Float {
    return when (elementTitle) {
        RATING -> rating.toFloat()
        AIRBABY -> airBabyfrezze.toFloat()
        BABY -> babyfrezze.toFloat()
        SHOULDER -> shoulderfrezze.toFloat()
        TURTLE -> turtlefrezze.toFloat()
        HEAD -> headfrezze.toFloat()
        CHAIR -> chairfrezze.toFloat()
        ELBOW -> elbowfrezze.toFloat()
        HEAD_HOLLOWBACK -> headhollowbackfrezze.toFloat()
        ONE_HAND -> onehandfrezze.toFloat()
        INVERT -> invertfrezze.toFloat()
        HOLLOWBACK -> hollowbackfrezze.toFloat()

        BACKSPIN -> backspin.toFloat()
        TURTLEMOVE -> turtle.toFloat()
        HEADSPIN -> headspin.toFloat()
        WINDMILL -> windmill.toFloat()
        MUCHMILL -> munchmill.toFloat()
        HALO -> halo.toFloat()
        FLARE -> flare.toFloat()
        WOLF -> wolf.toFloat()
        WEB -> web.toFloat()
        CRICKET -> cricket.toFloat()
        AIRFLARE -> airflare.toFloat()
        NINETYNINE -> ninetyNine.toFloat()
        UFO -> ufo.toFloat()
        ELBOW_AIRFLARE -> elbowairflare.toFloat()
        JACKHAMMER -> jackhammer.toFloat()
        SWIPES -> swipes.toFloat()
        DOUBLE -> double.toFloat()
        GRABMILL -> grabmill.toFloat()
        SUPERMAN -> superman.toFloat()
        TOMBSTONE -> tombstone.toFloat()
        WINDMILL_TO_HANDSTAND -> windmillToHandstand.toFloat()

        ANGLE -> angle.toFloat()
        BRIDGE -> bridge.toFloat()
        FINGERS -> finger.toFloat()
        PUSHUPS -> pushUps.toFloat()
        SITUPS -> sitUps.toFloat()
        HANDSTAND -> handstand.toFloat()
        HAND_WALK -> handWalk.toFloat()
        HAND_JUMP -> handJump.toFloat()
        HAND_TOUCH_LEGS -> handTouchLegs.toFloat()

        HORIZONT -> horizont.toFloat()
        PRESS_TO_HANDSTAND -> pressUpHandstand.toFloat()
        TURTLE_TO_HANDSTAND -> turtleToHandstand.toFloat()

        TWINE -> twine.toFloat()
        BUTTERFLY -> butterfly.toFloat()
        FOLD -> fold.toFloat()
        SHOULDERS -> shoulders.toFloat()
        else -> 0.0f
    }
}

fun PupilModel.getRecord(elementTitle: String): Int {
    return when (elementTitle) {
        /* BABY -> babyfrezze.toFloat()
         SHOULDER -> shoulderfrezze.toFloat()
         TURTLE -> turtlefrezze.toFloat()
         HEAD -> headfrezze.toFloat()
         CHAIR -> chairfrezze.toFloat()
         ELBOW -> elbowfrezze.toFloat()
         HEAD_HOLLOWBACK -> headhollowbackfrezze.toFloat()*/
        AIRBABY -> airBabyfrezzeRecord
        DOUBLE -> doubleRecord
        GRABMILL -> grabmillRecord
        SUPERMAN -> supermanRecord
        TOMBSTONE -> tombstoneRecord
        WINDMILL_TO_HANDSTAND -> windmillToHandstandRecord
        ONE_HAND -> onehandfrezzeRecord
        INVERT -> invertfrezzeRecord
        //      HOLLOWBACK -> hollowbackfrezze.toFloat()

        BACKSPIN -> backspinRecord
        //       TURTLEMOVE -> turtle.toFloat()
        HEADSPIN -> headspinRecord
        WINDMILL -> windmillRecord
        MUCHMILL -> munchmillRecord
        HALO -> haloRecord
        FLARE -> flareRecord
        WOLF -> wolfRecord
        WEB -> webRecord
        CRICKET -> cricketRecord
        AIRFLARE -> airflareRecord
        NINETYNINE -> ninetyNineRecord
        UFO -> ufoRecord
        ELBOW_AIRFLARE -> elbowairflareRecord
        JACKHAMMER -> jackhammerRecord
        //       SWIPES -> swipes.toFloat()

        //       ANGLE -> angle.toFloat()
        //       BRIDGE -> bridge.toFloat()
        //       FINGERS -> finger.toFloat()
        PUSHUPS -> pushUpsRecord
        //       SITUPS -> sitUps.toFloat()
        HANDSTAND -> handstandRecord
        HAND_WALK -> handWalkRecord
        HAND_JUMP -> handJumpRecord
        HAND_TOUCH_LEGS -> handTouchLegsRecord

        HORIZONT -> horizontRecord
        PRESS_TO_HANDSTAND -> pressUpHandstandRecord

        SIX_STEPS -> recordSixSteps
        FOUR_STEPS -> recordFourSteps
        THREE_STEPS -> recordThreeSteps
        RUSSIAN_STEPS -> recordRussianSteps
        SIX_TO_THREE_STEPS -> recordSixToThreeSteps
        SIX_TO_PRETZEL -> recordSixToPretzel
        SIX_TO_RUSSIAN_STEPS -> recordSixToRussianSteps
        THREE_ONE_LEG_STEPS -> recordThreeOneLegSteps
        SIX_TO_COFFEE_STEPS -> recordSixToCoffeeSteps
        TURTLE_TO_HANDSTAND -> recordTurtleToHandstand

        /*       TWINE -> twine.toFloat()
               BUTTERFLY -> butterfly.toFloat()
               FOLD -> fold.toFloat()
               SHOULDERS -> shoulders.toFloat()*/
        else -> 0
    }
}

fun PupilModel.setProgress(
    elementTitle: String,
    progress: Int
): PupilModel = when (elementTitle) {
    AIRBABY -> copy(airBabyfrezze = progress)
    BABY -> copy(babyfrezze = progress)
    SHOULDER -> copy(shoulderfrezze = progress)
    TURTLE -> copy(turtlefrezze = progress)
    HEAD -> copy(headfrezze = progress)
    CHAIR -> copy(chairfrezze = progress)
    ELBOW -> copy(elbowfrezze = progress)
    HEAD_HOLLOWBACK -> copy(headhollowbackfrezze = progress)
    ONE_HAND -> copy(onehandfrezze = progress)
    INVERT -> copy(invertfrezze = progress)
    HOLLOWBACK -> copy(hollowbackfrezze = progress)

    BACKSPIN -> copy(backspin = progress)
    TURTLEMOVE -> copy(turtle = progress)
    HEADSPIN -> copy(headspin = progress)
    WINDMILL -> copy(windmill = progress)
    MUCHMILL -> copy(munchmill = progress)
    HALO -> copy(halo = progress)
    FLARE -> copy(flare = progress)
    WOLF -> copy(wolf = progress)
    WEB -> copy(web = progress)
    CRICKET -> copy(cricket = progress)
    AIRFLARE -> copy(airflare = progress)
    NINETYNINE -> copy(ninetyNine = progress)
    UFO -> copy(ufo = progress)
    ELBOW_AIRFLARE -> copy(elbowairflare = progress)
    JACKHAMMER -> copy(jackhammer = progress)
    SWIPES -> copy(swipes = progress)
    DOUBLE -> copy(double = progress)
    GRABMILL -> copy(grabmill = progress)
    SUPERMAN -> copy(superman = progress)
    TOMBSTONE -> copy(tombstone = progress)
    WINDMILL_TO_HANDSTAND -> copy(windmillToHandstand = progress)

    ANGLE -> copy(angle = progress)
    BRIDGE -> copy(bridge = progress)
    FINGERS -> copy(finger = progress)
    PUSHUPS -> copy(pushUps = progress)
    SITUPS -> copy(sitUps = progress)
    HANDSTAND -> copy(handstand = progress)
    HAND_WALK -> copy(handWalk = progress)
    HAND_JUMP -> copy(handJump = progress)
    HAND_TOUCH_LEGS -> copy(handTouchLegs = progress)
    HORIZONT -> copy(horizont = progress)
    PRESS_TO_HANDSTAND -> copy(pressUpHandstand = progress)
    TURTLE_TO_HANDSTAND -> copy(turtleToHandstand = progress)

    TWINE -> copy(twine = progress)
    BUTTERFLY -> copy(butterfly = progress)
    FOLD -> copy(fold = progress)
    SHOULDERS -> copy(shoulders = progress)

    else -> this
}

fun PupilModel.setRecord(
    elementTitle: String,
    recordCount: Int
): PupilModel = when (elementTitle) {
    AIRBABY -> copy(airBabyfrezzeRecord = recordCount)
    ONE_HAND -> copy(onehandfrezzeRecord = recordCount)
    INVERT -> copy(invertfrezzeRecord = recordCount)

    BACKSPIN -> copy(backspinRecord = recordCount)
    HEADSPIN -> copy(headspinRecord = recordCount)
    WINDMILL -> copy(windmillRecord = recordCount)
    MUCHMILL -> copy(munchmillRecord = recordCount)
    HALO -> copy(haloRecord = recordCount)
    FLARE -> copy(flareRecord = recordCount)
    WOLF -> copy(wolfRecord = recordCount)
    WEB -> copy(webRecord = recordCount)
    CRICKET -> copy(cricketRecord = recordCount)
    AIRFLARE -> copy(airflareRecord = recordCount)
    NINETYNINE -> copy(ninetyNineRecord = recordCount)
    UFO -> copy(ufoRecord = recordCount)
    ELBOW_AIRFLARE -> copy(elbowairflareRecord = recordCount)
    JACKHAMMER -> copy(jackhammerRecord = recordCount)
    DOUBLE -> copy(doubleRecord = recordCount)
    GRABMILL -> copy(grabmillRecord = recordCount)
    SUPERMAN -> copy(supermanRecord = recordCount)
    TOMBSTONE -> copy(tombstoneRecord = recordCount)
    WINDMILL_TO_HANDSTAND -> copy(windmillToHandstandRecord = recordCount)

    PUSHUPS -> copy(pushUpsRecord = recordCount)
    HANDSTAND -> copy(handstandRecord = recordCount)
    HAND_WALK -> copy(handWalkRecord = recordCount)
    HAND_JUMP -> copy(handJumpRecord = recordCount)
    HAND_TOUCH_LEGS -> copy(handTouchLegsRecord = recordCount)
    HORIZONT -> copy(horizontRecord = recordCount)
    PRESS_TO_HANDSTAND -> copy(pressUpHandstandRecord = recordCount)

    SIX_STEPS -> copy(recordSixSteps = recordCount)
    FOUR_STEPS -> copy(recordFourSteps = recordCount)
    THREE_STEPS -> copy(recordThreeSteps = recordCount)
    RUSSIAN_STEPS -> copy(recordRussianSteps = recordCount)
    SIX_TO_THREE_STEPS -> copy(recordSixToThreeSteps = recordCount)
    SIX_TO_PRETZEL -> copy(recordSixToPretzel = recordCount)
    SIX_TO_RUSSIAN_STEPS -> copy(recordSixToRussianSteps = recordCount)
    THREE_ONE_LEG_STEPS -> copy(recordThreeOneLegSteps = recordCount)
    SIX_TO_COFFEE_STEPS -> copy(recordSixToCoffeeSteps = recordCount)
    TURTLE_TO_HANDSTAND -> copy(recordTurtleToHandstand = recordCount)

    else -> this

}
