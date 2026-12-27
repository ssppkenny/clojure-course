---
id: clojure/game-loop
title: A Game Is a Loop Over a Pure Step
source: original
requires: [clojure/pure-core-thin-shell]
---
The first app of *The ClojureScript Playbook* by Nicolas Modrzyk is Pong: a ball, a paddle, walls and a score. Its architecture is the
one you already know, with a twist for time: a game does not wait for events, it **ticks**. About sixty times a second the loop
calls one function that moves the world one step forward. The code and exercises here are original, and the game is a small text version of Pong so that it runs
on the JVM and every frame can be read as a list of strings.

## The state of a game

The whole game is one map: the size of the field, the ball (its place and its speed in each direction), the paddle, the score and whether the game is still
running.

```clojure
{:width 10 :height 6
 :ball   {:x 5 :y 2 :dx 1 :dy 1}
 :paddle {:x 6 :w 4}
 :score 0 :running? true}
```

## The step is a pipeline

One tick is several small rules: move the ball; bounce it off the walls; bounce it off the paddle; check whether it was missed. Each rule is a pure function from a state to a state,
and the tick is the chain:

```clojure
(defn step [state]
  (if (:running? state)
    (-> state move-ball bounce-walls bounce-paddle check-miss)
    state))
```

This is the real secret of the chapter. A rule you add later (the ball gets faster after five hits; a power-up) is one more function in the chain, and
each function is tested alone with a tiny map. The order of the chain matters: you check for the walls after the move, because it is the move that
puts the ball in the wall.

## Input is an event

The keyboard does not change the paddle directly. It makes an event, `[:left]` or `[:right]`, and a `handle-input` function turns the state and the event into a new state.
In one frame the loop first applies the events that arrived since the last frame, and then calls `step`.

## The loop is a reduce

In the browser, `requestAnimationFrame` calls your function for every frame. In a test you do not need a browser: **a loop over frames is a `reduce`**. Give it the starting
state and a list with the input events of each frame, and you get the state after the last frame, exactly as it would happen live. A game that you can replay is a game that you can test, and
a bug that a player reports becomes a list of inputs.

## Drawing

`render` turns the state into a vector of strings, one for each row: `.` for the field, `o` for the ball, `=` for the paddle on the last row. A canvas does the same with
rectangles. The shell would call it after each frame.

## Exercises
