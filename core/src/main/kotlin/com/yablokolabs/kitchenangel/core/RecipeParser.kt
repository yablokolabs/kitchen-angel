package com.yablokolabs.kitchenangel.core

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

sealed interface ParseResult {
    data class Ok(val recipe: Recipe) : ParseResult
    data class Invalid(val errors: List<String>) : ParseResult
}

/** Reads recipe JSON (from a file or a language model) and accepts it only if every step can be placed and run. */
object RecipeParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): ParseResult {
        val recipe = try {
            json.decodeFromString(Recipe.serializer(), text)
        } catch (e: SerializationException) {
            return ParseResult.Invalid(listOf("not a valid recipe: ${e.message}"))
        } catch (e: IllegalArgumentException) {
            return ParseResult.Invalid(listOf("not a valid recipe: ${e.message}"))
        }
        val errors = validate(recipe)
        return if (errors.isEmpty()) ParseResult.Ok(recipe) else ParseResult.Invalid(errors)
    }

    fun validate(recipe: Recipe): List<String> {
        val errors = mutableListOf<String>()
        if (recipe.title.isBlank()) errors += "recipe has no title"
        if (recipe.dishes.isEmpty()) errors += "recipe has no dishes"
        if (recipe.steps.isEmpty()) errors += "recipe has no steps"

        val ids = recipe.steps.map { it.id }
        ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            .forEach { errors += "step id '$it' is used more than once" }
        val known = ids.toSet()

        for (step in recipe.steps) {
            if (step.id.isBlank()) errors += "a step has a blank id"
            if (step.text.isBlank()) errors += "step '${step.id}' has no instruction text"
            if (step.dish !in recipe.dishes) errors += "step '${step.id}' names unknown dish '${step.dish}'"
            step.timerSeconds?.let { if (it <= 0) errors += "step '${step.id}' has a timer of $it seconds" }
            step.after.filter { it !in known }
                .forEach { errors += "step '${step.id}' waits for unknown step '$it'" }
            if (step.id in step.after) errors += "step '${step.id}' waits for itself"
        }
        if (errors.isEmpty()) findCycle(recipe)?.let { errors += "steps wait for each other in a loop: ${it.joinToString(" -> ")}" }
        return errors
    }

    private fun findCycle(recipe: Recipe): List<String>? {
        val after = recipe.steps.associate { it.id to it.after }
        val state = mutableMapOf<String, Int>() // 1 = on path, 2 = done
        val path = ArrayDeque<String>()
        fun visit(id: String): List<String>? {
            when (state[id]) {
                1 -> return path.dropWhile { it != id } + id
                2 -> return null
            }
            state[id] = 1
            path.addLast(id)
            for (dep in after[id].orEmpty()) visit(dep)?.let { return it }
            path.removeLast()
            state[id] = 2
            return null
        }
        for (id in after.keys) visit(id)?.let { return it }
        return null
    }
}
