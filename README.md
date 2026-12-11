<p align="center"><img src="brand/logo-512.png" width="128" alt="Kitchen Angel logo"></p>

# Kitchen Angel

A mixed-reality cooking guide for people who think they can't cook.

Recipes assume skills a beginner does not have: what "dice" looks like, when oil is hot, how to run two pans at once. Kitchen Angel puts the recipe into your kitchen. Each step appears where it happens: a guide shows the motion at the counter, a timer floats above the burner it belongs to, and you move on with a pinch or a look. Two dishes cook at once because every burner keeps its own timer and its own next step.

Target platform: PICO mixed-reality headsets (Android, Kotlin).

## Status

Early. This repository holds the platform-independent core today; the headset app comes next.

| Part | State |
|---|---|
| Recipe model and validation | done |
| Cooking session: parallel burner timers, next-step focus | done |
| Built-in two-dish recipe | done |
| Prompt that turns any recipe into placed steps | done |
| Headset app (passthrough, anchors, hand and eye input) | not started |

## Layout

- `brand/` — logo (SVG and PNG) and Android launcher icons.
- `docs/` — how the project is built with an AI coding agent, with the prompt log.
- `core/` — plain Kotlin, no Android dependency. Recipe model, parser and validator, cooking session, built-in recipes.

## Build and test

Needs JDK 17.

```sh
./gradlew test
```

## Recipe format

A recipe is JSON. Every step names a dish, an action, a place in the kitchen and the steps it waits for:

```json
{"id": "s3", "dish": "Garlic spinach", "action": "fry", "place": "burner-2",
 "text": "Add the garlic. Stir until it is pale gold, not brown.",
 "timerSeconds": 45, "after": ["s2"]}
```

- `action`: cut, pour, stir, boil, fry, drain, season, plate
- `place`: counter, sink, burner-1, burner-2

`RecipeParser` rejects a recipe with a missing place or action, an unknown dish, a bad timer, a reference to a step that does not exist, or steps that wait for each other in a loop.

## License

MIT
