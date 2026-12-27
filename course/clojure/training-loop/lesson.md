---
id: clojure/training-loop
title: A Model You Can Watch Learn: The Training Controller
source: original
requires: [clojure/pure-core-thin-shell]
---
Chapter 9 of *The ClojureScript Playbook* by Nicolas Modrzyk builds a neural network in the browser and lets you *watch* it learn: buttons start and stop the training, a picture shows which part of the plane the network thinks is "yes", and a chart shows the error going down.
The mathematics is a chapter of its own, but the **architecture** is simple and applies to anything that learns, searches or simulates for a long time. The code and exercises here are original. The model in them is a perceptron (one neuron, so that the numbers stay small); the controller around it does not know that.

## The idea: one epoch per tick

A model is **data**: a map of weights. Learning is a **pure function** `train-epoch: (model, examples, learning-rate) → model` that goes once through the examples. A long training run in one call would freeze a browser page, so the chapter does the opposite: a timer
calls *one epoch* every few milliseconds, draws, and calls the next. The page stays alive and you see each step.

```
 buttons ─▶ [:start] [:stop] [:tick] [:reset] ─▶ trainer-update (pure) ─▶ trainer state ─▶ views
                      ▲                                                        │
   timer (the shell) ─┘  while running? sends [:tick]            model, epoch, history of accuracy
```

The **trainer state** is a map: `{:model .. :data .. :lr .. :epoch 0 :running? false :history []}`. The `:history` has the accuracy after each epoch, and it is what a chart draws.

## Why a controller is worth having

- The same code runs a model of any size. Only `train-epoch` and `accuracy` know what the model is.
- The buttons are not state of their own: whether *Start* is disabled is a function of `:running?`. Two flags that can disagree cannot appear.
- **Stopping itself** (when the accuracy is 1.0) is a rule of the update function, not of the timer. The timer can keep sending ticks; the controller ignores them when it is not running.
- A *diagnostic* (a text picture of where the model says yes) is a pure function of the model, and can be tested.

## What a perceptron cannot learn

A perceptron answers `1` if `w·x + b ≥ 0`, so it draws one straight line. AND and OR can be separated by a line; **XOR cannot**. The XOR accuracy stays at 50% for ever, which is a good test for
your controller (it must go on without crashing and without claiming success), and the reason the book moves to a network with a hidden layer, trained by backpropagation.

## Exercises
