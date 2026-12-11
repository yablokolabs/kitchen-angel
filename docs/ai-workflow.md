# How Kitchen Angel is built with an AI coding agent

Kitchen Angel is built by one developer working with an AI coding agent. The developer sets the direction and makes the product decisions. The agent writes most of the code and tests, then checks its own work against written acceptance criteria before anything is committed. This file is the running log of that work, so anyone can see what the agent did and what the human decided.

## Tools and models

| Tool | Model | Used for |
|---|---|---|
| Claude Code (CLI) | Claude Sonnet 5.5 | Core Kotlin code, unit tests, recipe format, model prompt, README, logo drafts |
| Gradle 9.9.4, Kotlin 2.5.0, JDK 17 | — | Build and test |

The PICO CLI and the PICO Spatial SDK join this table when the headset app starts; their setup runs on a macOS machine with the official emulator.

## How a change is made

1. The developer states the goal in plain words.
2. The agent restates it as a one-sentence goal plus a short list of features, and the developer confirms or corrects it before any code is written.
3. The agent writes checkable acceptance criteria for the whole project, each with the test or command that proves it.
4. The agent writes code and tests, runs them, and only reports a criterion as met when the command output shows it.
5. Anything visual (logo, screens, video) is rendered and looked at before it is shown to the developer.

## Prompt log

Developer prompts are quoted as written. Agent actions are summarised.

### 2026-12-10 — the idea

> "i was thinking maybe it helps in cooking for someone who's not good at it, coz VR or MR can show the steps visually and the person can follow - what u think ?"

The agent proposed placing every step where it happens in the real kitchen rather than on a floating panel: a timer above each burner so two dishes cook at once, cut and pour guides on the real surfaces, hands-free next step, and any pasted recipe turned into placed steps by a language model.

> "yes its like an angel guiding them showing them how to cook with steps visualized"

The agent added an animated guide with "ghost hands" that demonstrates each motion at its spot, and named the project Kitchen Angel. The developer confirmed the name and the Android (Kotlin) platform.

### 2026-12-11 — the core

> "sure go ahead and push to remote repo too"

The agent wrote the platform-independent `core` module:

- `Recipe.kt`: the step model (dish, action, place, text, quantity, timer, dependencies).
- `RecipeParser.kt`: accepts recipe JSON from a file or a model, and rejects missing places or actions, unknown dishes, bad timers, unknown dependencies and dependency loops, with one readable error per problem.
- `CookingSession.kt`: runs a recipe with one timer per place, so two burners count down at once. The most urgent timer leads, and an overdue timer takes the guide's focus.
- `RecipePrompt.kt`: the instructions that make a language model return recipe JSON the parser accepts.
- A built-in two-dish recipe (cherry tomato spaghetti with garlic spinach) that uses both burners.
- 14 unit tests. One test cooks the whole meal on a simulated clock and checks that the spinach is finished while the pasta is still cooking.

> "logo icon etc are done too ?"

They were not. The agent drew three logo options as SVG, rendered them at launcher sizes down to 24 px, fixed one that read as a magnifying glass, and sent a comparison page for the developer to choose from.
