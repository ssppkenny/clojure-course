---
id: clojure/functional-sketch
title: A Sketch Is Setup, Update and Draw
source: original
requires: [clojure/animation-from-time]
---
Chapter 3 of *The ClojureScript Playbook* by Nicolas Modrzyk makes generative art with Quil, a library for drawing. Quil has a way of working that is worth copying
even if you never draw a picture: a sketch is **three functions**. `setup` returns the first state. `update` turns a state into the next state. `draw` takes a state and draws it. Quil keeps the loop
and the canvas. This is the same shape as lesson one, and the lesson here adds one more step: **make `draw` return data** instead of drawing. The code and exercises
here are original.

## The contract

```clojure
{:setup  (fn [] state0)
 :update (fn [state] next-state)
 :draw   (fn [state] ... )}
```

The library calls `setup` once, and then for every frame `update`, then `draw`. You never write the loop and you never keep a global variable. The state that `setup` returns is the
only memory of the sketch.

## draw returns a list of shapes

In Quil, `draw` calls functions such as `fill`, `ellipse` and `line` that change a canvas, which are effects. A better design is to let `draw` return **a vector of drawing commands**,
each one a map: `{:op :circle :x 10 :y 20 :r 5 :hue 120}`, `{:op :line :x1 0 :y1 0 :x2 10 :y2 10}`. Then:

- you can test a drawing with `=`, without a canvas;
- a **layer** is a function that returns commands, and a picture is the `concat` of its layers (the first layer is at the back);
- the one place with effects is a small **interpreter** that turns each command into a real shape, for a canvas or for an SVG picture.

An interpreter that makes hiccup for an SVG picture is only a function from a command to a vector, so it is pure too, and you can see its output as text.

## Recursion makes art

A tree is a line with two smaller trees on its end. A function that draws a tree is `branch(x, y, length, angle, depth)`: it makes a line, and then the two sub-branches, a bit shorter and turned
to the left and to the right, until the depth is 0. In this design it **returns** the lines: it adds them to a vector and no canvas is needed.

## Exercises
