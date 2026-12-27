---
id: clojure/entities-and-systems
title: Entities and Systems: How a Bigger Game Is Organised
source: original
requires: [clojure/game-loop]
---
Chapter 8 of *The ClojureScript Playbook* by Nicolas Modrzyk is "The Game Corner": a space-invaders shooter and a Tetris, drawn with PixiJS. The pong lesson had one ball and one paddle. A shooter has dozens of things that appear, move, hit each other and disappear, and a single
`step` function would grow into a mess. The chapter's answer is an old one from game programming: **entities and systems**. The code and exercises here are original, and the game is the same kind of shooter, played on a grid of numbers with no graphics library.

## Entities are data, grouped by kind

An entity is a map with a place and a size: `{:x 10 :y 9 :w 1 :h 1}`. The world keeps the player, a vector of bullets and a vector of enemies, and the things that belong to the whole game (the score, the keys that are held down, whether the game is over).
There are no objects with methods, and no sprite is stored in the state: PixiJS sprites are a *picture* of the world, and a small function would make or move them from the data after each tick. Keep the sprites out of the game state.

## Systems are functions of the world

A **system** does one job to the whole world: `(system world dt) → world`.

| system | job |
|---|---|
| input | the keys that are down move the player |
| fire | the fire key creates a bullet (if there is none on screen) |
| move | bullets go up, enemies come down, bullets that left the screen are removed |
| collision | a bullet that touches an enemy removes both and gives points |
| over | an enemy that reaches the player ends the game |

A tick is a `reduce` of the world through the vector of systems, **in order**:

```clojure
(reduce (fn [world system] (system world dt)) world systems)
```

`dt` is the time since the last tick, so that the speed does not depend on how fast the computer is: a distance is a speed times `dt`.

## Why this is the architecture of bigger games

- **Adding a feature is adding a system** (a shield, a power-up, sound effects) and putting it in the vector. The others do not change.
- **Each system is tested alone**, with a tiny world that has only what it needs.
- **The order is data.** To let a bullet that was just fired move in the same tick, put `fire` before `move`; the vector shows it at a glance.
- **The loop is the same as before.** The shell calls `tick` on every frame; here a `reduce` over a list of key sets plays a whole game, so a game can be replayed in a test.

## Exercises
