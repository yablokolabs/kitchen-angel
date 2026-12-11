package com.yablokolabs.kitchenangel.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Where in the kitchen a step happens. The headset anchors each place to a real surface. */
@Serializable
enum class Place {
    @SerialName("counter") COUNTER,
    @SerialName("sink") SINK,
    @SerialName("burner-1") BURNER_1,
    @SerialName("burner-2") BURNER_2;

    val isBurner: Boolean get() = this == BURNER_1 || this == BURNER_2
}

/** The motion the guide demonstrates at the step's place. */
@Serializable
enum class Action {
    @SerialName("cut") CUT,
    @SerialName("pour") POUR,
    @SerialName("stir") STIR,
    @SerialName("boil") BOIL,
    @SerialName("fry") FRY,
    @SerialName("drain") DRAIN,
    @SerialName("season") SEASON,
    @SerialName("plate") PLATE,
}

@Serializable
data class Step(
    val id: String,
    val dish: String,
    val action: Action,
    val place: Place,
    val text: String,
    val quantity: String? = null,
    /** When set, the step runs a countdown above its place. */
    val timerSeconds: Int? = null,
    /** Ids of steps that must be complete before this one can start. */
    val after: List<String> = emptyList(),
)

@Serializable
data class Recipe(
    val title: String,
    val dishes: List<String>,
    val steps: List<Step>,
)
