---
id: clojure/animation-from-time
title: Animation as a Function of Time
source: original
requires: [clojure/game-loop]
---
In the game lesson the ball moved a little each tick: the new state came from the old state. That is one way to animate. There is a second way, and
the second chapter of *The ClojureScript Playbook* by Nicolas Modrzyk uses it for a wall of pulsing picture tiles: **do not keep a changing state at all**. Keep the
tiles as plain data that never change, and compute how each tile looks **from the time**. The code and exercises here are original; the tiles are drawn as characters in text.

## Two kinds of animation

| | state changes | a function of time |
|---|---|---|
| what you keep | the current state, updated each tick | fixed data, plus the clock and the mouse |
| the frame is | `step` of the last state | `frame(t)` from scratch |
| good for | things that react (a ball, a player) | repeating patterns (waves, pulses) |
| jump to second 10? | you must run all the steps | just call `frame(10)` |

Because a frame is a pure function of `t`, you can draw any moment, go backwards, or draw ten frames at the same time to compare them.

## The architecture

```
 tiles (data, never change) ─┐
 time t (from the clock)  ───┼─▶ tile-scale (pick by mode) ─▶ scales ─▶ render ─▶ picture
 mouse (an input)  ──────────┘
```

- The **tiles** are made once: a grid of maps with a column, a row and the place of the centre.
- A **wave** is `1 + 0.5 · sin(t − phase)`, which goes up and down between 0.5 and 1.5. The `phase` says *where the wave is*: a tile with a different phase is
  at a different point of the wave, and so the wave seems to travel.
- A **mode** decides where the phase comes from. In the `:horizontal` mode it is the distance of the tile from the mouse in x; in the `:radial` mode it is the straight distance
  from the mouse; in `:static` there is no wave.
- The modes are kept in a **map from a keyword to a function**. To add a mode, you add one entry. This is the simplest kind of dispatch, and it needs no `defmulti`.
- The **render** turns each scale into a character: a big scale into `@`, a small one into `.`.

## Exercises
