package com.yablokolabs.kitchenangel.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RecipeParserTest {
    private fun step(id: String, extra: String = "") =
        """{"id":"$id","dish":"Soup","action":"stir","place":"burner-1","text":"Stir it"$extra}"""

    private fun recipe(vararg steps: String) =
        """{"title":"Soup","dishes":["Soup"],"steps":[${steps.joinToString(",")}]}"""

    private fun errorsOf(json: String): List<String> = assertIs<ParseResult.Invalid>(RecipeParser.parse(json)).errors

    @Test fun acceptsAValidRecipe() {
        val result = assertIs<ParseResult.Ok>(RecipeParser.parse(recipe(step("a"), step("b", ""","after":["a"]"""))))
        assertEquals(listOf("a", "b"), result.recipe.steps.map { it.id })
    }

    @Test fun ignoresExtraFieldsAModelMightAdd() {
        assertIs<ParseResult.Ok>(RecipeParser.parse(recipe(step("a", ""","confidence":0.9"""))))
    }

    @Test fun rejectsAStepWithoutAPlace() {
        val json = recipe("""{"id":"a","dish":"Soup","action":"stir","text":"Stir it"}""")
        assertTrue(errorsOf(json).single().contains("place"))
    }

    @Test fun rejectsAStepWithoutAnAction() {
        val json = recipe("""{"id":"a","dish":"Soup","place":"counter","text":"Stir it"}""")
        assertTrue(errorsOf(json).single().contains("action"))
    }

    @Test fun rejectsAnUnknownPlace() {
        val json = recipe("""{"id":"a","dish":"Soup","action":"stir","place":"oven-9","text":"Stir it"}""")
        assertTrue(errorsOf(json).single().contains("oven-9"))
    }

    @Test fun rejectsTextThatIsNotJson() {
        assertTrue(errorsOf("Here is your recipe: boil water").single().startsWith("not a valid recipe"))
    }

    @Test fun reportsEveryStructuralProblem() {
        val errors = errorsOf(
            """{"title":"Soup","dishes":["Soup"],"steps":[
              {"id":"a","dish":"Stew","action":"stir","place":"counter","text":" "},
              {"id":"a","dish":"Soup","action":"boil","place":"burner-1","text":"Boil","timerSeconds":0,"after":["zzz"]}
            ]}"""
        )
        assertEquals(
            listOf(
                "step id 'a' is used more than once",
                "step 'a' has no instruction text",
                "step 'a' names unknown dish 'Stew'",
                "step 'a' has a timer of 0 seconds",
                "step 'a' waits for unknown step 'zzz'",
            ),
            errors,
        )
    }

    @Test fun rejectsStepsThatWaitForEachOtherInALoop() {
        val errors = errorsOf(recipe(step("a", ""","after":["c"]"""), step("b", ""","after":["a"]"""), step("c", ""","after":["b"]""")))
        assertEquals(listOf("steps wait for each other in a loop: a -> c -> b -> a"), errors)
    }

    @Test fun builtInRecipeIsValidAndUsesTwoBurners() {
        val recipe = BuiltInRecipes.pastaAndSpinach()
        assertEquals(2, recipe.dishes.size)
        assertEquals(13, recipe.steps.size)
        assertEquals(setOf(Place.BURNER_1, Place.BURNER_2), recipe.steps.map { it.place }.filter { it.isBurner }.toSet())
    }
}
