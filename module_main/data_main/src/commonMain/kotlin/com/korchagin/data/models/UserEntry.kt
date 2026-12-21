package com.korchagin.data.models

import com.korchagin.module_common.Gender

@kotlinx.serialization.Serializable
data class UserEntry(

    //---------> Personal information ---------->
    val id: String,
    val name: String,
    val nick: String,
    val email: String,
    val avatar: String,
    val authUid: String,
    val gender: Gender,
    val born: String,
    val breaking_start: String,
    val country: String,
    val city: String,
    val coach: String,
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
    val freeze_rating: Double,
    val powermove_rating: Double,
    val ofp_rating: Double,
    val streching_rating: Double,
    val battle_rating: Double,
    val battle_cur_position: Int,
    val battle_new_position: Int,
    val new_position: Int,
    val current_position: Int,

    //<--------- Rating <----------

    //---------> FREZZE ---------->

    val airBabyfrezze: Int,
    val airBabyfrezze_record: Int,
    val babyfrezze: Int,
    val chairfrezze: Int,
    val elbowfrezze: Int,
    val headfrezze: Int,
    val headhollowbackfrezze: Int,
    val hollowbackfrezze: Int,
    val invertfrezze: Int,
    val invertfrezze_record: Int,
    val onehandfrezze: Int,
    val onehandfrezze_record: Int,
    val shoulderfrezze: Int,
    val turtlefrezze: Int,

    //<--------- FREZZE <----------

    //-------> POWER MOVE ------------->

    val airflare: Int,
    val airflare_record: Int,
    val backspin: Int,
    val backspin_record: Int,
    val cricket: Int,
    val cricket_record: Int,
    val double: Int,
    val double_record: Int,
    val elbowairflare: Int,
    val elbowairflare_record: Int,
    val flare: Int,
    val flare_record: Int,
    val grabmill: Int,
    val grabmill_record: Int,
    val jackhammer: Int,
    val jackhammer_record: Int,
    val halo: Int,
    val halo_record: Int,
    val headspin: Int,
    val headspin_record: Int,
    val munchmill: Int,
    val munchmill_record: Int,
    val ninety_nine: Int,
    val ninety_nine_record: Int,
    val superman: Int,
    val superman_record: Int,
    val swipes: Int,
    val tombstone: Int,
    val tombstone_record: Int,
    val turtle: Int,
    val ufo: Int,
    val ufo_record: Int,
    val web: Int,
    val web_record: Int,
    val windmill: Int,
    val windmill_record: Int,
    val windmillToHandstand: Int,
    val windmillToHandstand_record: Int,
    val wolf: Int,
    val wolf_record: Int,

    //<-------- POWER MOVE <-------------

    //-----------> OFP ------------->

    val angle: Int,
    val bridge: Int,
    val finger: Int,
    val handstand: Int,
    val handstand_record: Int,
    val hand_jump: Int,
    val hand_jump_record: Int,
    val hand_touch_leg: Int,
    val hand_touch_leg_record: Int,
    val hand_walk: Int,
    val hand_walk_record: Int,
    val horizont: Int,
    val horizont_record: Int,
    val pushups: Int,
    val pushups_record: Int,
    val sit_ups: Int,
    val press_up_handstand: Int,
    val press_up_handstand_record: Int,
    val turtle_to_handstand: Int,

    //<----------- OFP <-------------

    //--------> stretching ------------>

    val butterfly: Int,
    val fold: Int,
    val shoulders: Int,
    val twine: Int,

    //<-------- stretching <-------------

    //--------> records ------------>

    val record_six_steps: Int,
    val record_four_steps: Int,
    val record_three_steps: Int,
    val record_russian_steps: Int,
    val record_six_and_three_steps: Int,
    val record_six_and_pretzel: Int,
    val record_six_and_russian_steps: Int,
    val record_three_one_leg_steps: Int,
    val record_six_and_coffee_steps: Int,
    val record_turtle_to_handstand: Int

    //<-------- records <-------------


)
