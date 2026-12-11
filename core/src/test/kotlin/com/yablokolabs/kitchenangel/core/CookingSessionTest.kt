package com.yablokolabs.kitchenangel.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CookingSessionTest {
    private val sec = 1000L

    @Test fun twoBurnerTimersRunAtOnceAndTheSoonerOneLeads() {
        val s = CookingSession(BuiltInRecipes.pastaAndSpinach())
        s.complete("p1", 0); s.start("p2", 0)
        s.complete("s1", 0); s.start("s2", 10 * sec)

        val timers = s.timers(20 * sec)
        assertEquals(listOf("s2", "p2"), timers.map { it.step.id })
        assertEquals(listOf(50 * sec, 460 * sec), timers.map { it.remainingMillis })
    }

    @Test fun aBurnerHoldsOnlyOneTimer() {
        val s = CookingSession(BuiltInRecipes.pastaAndSpinach())
        s.complete("p1", 0); s.start("p2", 0)
        s.complete("s1", 0); s.start("s2", 0)
        s.complete("s2", 60 * sec)
        // s3 is on burner 2, which is now free; p3 is untimed, so nothing on burner 1 may start a second timer.
        assertTrue(s.ready().any { it.id == "s3" })
        assertFalse(s.ready().any { it.place == Place.BURNER_1 && it.timerSeconds != null })
    }

    @Test fun anOverdueTimerTakesTheGuidesFocus() {
        val s = CookingSession(BuiltInRecipes.pastaAndSpinach())
        s.complete("p1", 0); s.start("p2", 0)
        assertEquals("c1", s.focus(100 * sec)?.id)
        assertEquals("p2", s.focus(480 * sec)?.id)
    }

    @Test fun aStepCannotStartBeforeWhatItWaitsFor() {
        val s = CookingSession(BuiltInRecipes.pastaAndSpinach())
        assertFailsWith<IllegalStateException> { s.start("p2", 0) }
        assertFailsWith<IllegalStateException> { s.complete("p7", 0) }
    }

    @Test fun theWholeMealFinishesWithBothDishesInterleaved() {
        val recipe = BuiltInRecipes.pastaAndSpinach()
        val s = CookingSession(recipe)
        var now = 0L
        val order = mutableListOf<String>()
        while (!s.isFinished) {
            val due = s.timers(now).firstOrNull { it.isDue }
            if (due != null) { s.complete(due.step.id, now); order += due.step.id; continue }
            val next = s.ready().firstOrNull()
            if (next != null) {
                s.start(next.id, now)
                if (next.timerSeconds == null) { s.complete(next.id, now); order += next.id }
                continue
            }
            now += sec
        }
        assertEquals(recipe.steps.size, order.size)
        assertEquals("p7", order.last())
        // The spinach is finished while the pasta is still cooking.
        assertTrue(order.indexOf("s5") < order.indexOf("p4"))
        assertTrue(now < (480 + 600 + 60) * sec)
    }
}
