# AgesOfMan

Mankind gets worse. Zeus drowns everyone. Two people repopulate the world by throwing rocks
over their shoulders without looking. **Story #6 — the era `ages-of-man`.**

## This is the chapter the spirit queue was built for

Everybody dies. Not a boss fight — **the entire mortal population of the server is dissolved
back into the queue in a single moment**, because a god decided we weren't worth keeping.

Then two survivors stand on a mountain and throw stones behind them, and **each stone pulls
the player at the front of the spirit queue back into a body.** Longest wait, first out of the
dark, and everyone can watch whose turn it is.

A server that's been running for months has a queue full of people who were *once* somebody —
a Titan, a sworn soldier, an Olympian who got deposed. The flood empties the world and the
stones refill it, in order. Every system in the engine is load-bearing in that one scene: the
queue, essence, epithets, the default role, sealing.

## The trigger is another addon's data

Zeus does not get `/power flood` because an admin typed a command. He gets it when mankind has
**actually earned it** — when enough mortals have driven their favor below −50 and Nemesis is
already hunting them.

That number is kept by **OlympianOrder's hubris system**, which this addon never imports, never
depends on and never speaks to. The human race earns its own destruction, measured by a jar that
has no idea this one exists. (No OlympianOrder installed? Then there are no gods to offend, the
objective waits, and that's correct.)

## The beats

| | |
|---|---|
| `/power warn` | **Prometheus**, from the rock, gets a message to his son. He saves exactly one person, and it's the last thing he ever does for us. |
| `/power ark` | **Deucalion** builds a wooden chest. It looks ridiculous. Everyone laughs. Everything within 16 blocks of it survives, and he chooses who he tells. |
| `/power flood` | Nine days of rain, in-world: storm, water at your feet, no bottom. Every mortal outside the chest is released **quietly** — sixty death messages would be a *list*, and this is not a list. Then the `mortal` role is **sealed**, which is what makes it stick: the engine's reincarnation rule checks whether the default role is still open, and there is no such thing as a human being any more. |
| `/power stones` | Cobblestone. Her bones, as it turns out. One stone, one person, out of the queue in order. |

## What it needed from the engine

One addition: `roles.release(uuid, reason, quiet = true)`. Drowning the human race should be a
single line of narration, not sixty broadcasts saying "Mortal is no more."
