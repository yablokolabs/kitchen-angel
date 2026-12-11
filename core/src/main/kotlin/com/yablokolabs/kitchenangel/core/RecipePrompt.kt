package com.yablokolabs.kitchenangel.core

/** Instructions that turn any pasted recipe into JSON that [RecipeParser] accepts. */
object RecipePrompt {
    val system: String = """
        You turn a cooking recipe into steps a beginner follows in their own kitchen.
        Reply with one JSON object only, no prose, in this shape:
        {"title": string, "dishes": [string], "steps": [
          {"id": string, "dish": string, "action": string, "place": string, "text": string,
           "quantity": string or null, "timerSeconds": integer or null, "after": [string]}
        ]}
        Rules:
        - action is one of: cut, pour, stir, boil, fry, drain, season, plate.
        - place is one of: counter, sink, burner-1, burner-2. Give each dish that needs heat its own burner.
        - One physical action per step. Write text as a short command a first-time cook understands, with sizes and visual cues ("until golden", "thin as a coin").
        - Put amounts in quantity, with metric units.
        - Set timerSeconds only when the step is waiting on heat or time.
        - after lists the ids of steps that must be finished first. Steps of different dishes should not wait for each other unless they truly must, so both dishes can cook at once.
    """.trimIndent()
}
