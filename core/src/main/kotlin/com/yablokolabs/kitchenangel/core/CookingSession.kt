package com.yablokolabs.kitchenangel.core

/** A countdown pinned above one place. [remainingMillis] is negative when the timer is overdue. */
data class PlaceTimer(val step: Step, val remainingMillis: Long) {
    val isDue: Boolean get() = remainingMillis <= 0
}

/**
 * Tracks one cook through a validated recipe. Several steps can run at once, one timer per place,
 * so two dishes cook in parallel. All times are milliseconds from the caller's clock.
 */
class CookingSession(val recipe: Recipe) {
    private val byId = recipe.steps.associateBy { it.id }
    private val done = mutableSetOf<String>()
    private val running = linkedMapOf<String, Long>() // step id -> ends at

    init {
        val errors = RecipeParser.validate(recipe)
        require(errors.isEmpty()) { "invalid recipe: ${errors.joinToString("; ")}" }
    }

    val isFinished: Boolean get() = done.size == recipe.steps.size

    fun isDone(stepId: String): Boolean = stepId in done

    /** Steps the cook may begin now, in recipe order. */
    fun ready(): List<Step> = recipe.steps.filter { step ->
        step.id !in done && step.id !in running &&
            step.after.all { it in done } &&
            !(step.timerSeconds != null && placeBusy(step.place))
    }

    /** Running countdowns, the most urgent first. */
    fun timers(now: Long): List<PlaceTimer> =
        running.map { (id, endsAt) -> PlaceTimer(byId.getValue(id), endsAt - now) }
            .sortedBy { it.remainingMillis }

    /** The one step the guide should point at now: an overdue timer first, then the next ready step. */
    fun focus(now: Long): Step? =
        timers(now).firstOrNull { it.isDue }?.step ?: ready().firstOrNull()

    /** Begins a step. A timed step starts its countdown; an untimed one waits for [complete]. */
    fun start(stepId: String, now: Long) {
        val step = stepOf(stepId)
        check(step in ready()) { "step '$stepId' cannot start yet" }
        if (step.timerSeconds != null) running[stepId] = now + step.timerSeconds * 1000L
    }

    /** Marks a step finished. A timed step can finish once its countdown has started. */
    fun complete(stepId: String, now: Long) {
        val step = stepOf(stepId)
        check(stepId !in done) { "step '$stepId' is already done" }
        if (step.timerSeconds != null) {
            check(stepId in running) { "step '$stepId' has not been started" }
            running.remove(stepId)
        } else {
            check(step.after.all { it in done }) { "step '$stepId' is waiting for other steps" }
        }
        done += stepId
    }

    private fun placeBusy(place: Place) = running.keys.any { byId.getValue(it).place == place }

    private fun stepOf(id: String) = byId[id] ?: throw IllegalArgumentException("no step '$id'")
}
