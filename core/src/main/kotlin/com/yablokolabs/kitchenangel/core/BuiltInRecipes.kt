package com.yablokolabs.kitchenangel.core

/** Recipes that ship with the app. */
object BuiltInRecipes {
    fun pastaAndSpinach(): Recipe = load("recipes/pasta-and-spinach.json")

    private fun load(path: String): Recipe {
        val text = BuiltInRecipes::class.java.classLoader.getResource(path)?.readText()
            ?: error("missing resource $path")
        return when (val result = RecipeParser.parse(text)) {
            is ParseResult.Ok -> result.recipe
            is ParseResult.Invalid -> error("built-in recipe $path is invalid: ${result.errors}")
        }
    }
}
