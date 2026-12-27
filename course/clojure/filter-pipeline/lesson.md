---
id: clojure/filter-pipeline
title: A Filter Pipeline for a Stream of Frames
source: original
requires: [clojure/declarative-charts]
---
Chapter 7 of *The ClojureScript Playbook* by Nicolas Modrzyk plays with video: the camera feeds a canvas, and filters change every frame (negative, grayscale, black and white, a "matrix" of letters). The code of the chapter is full of browser details,
but its architecture is clean and can be seen without a camera: **frames flow through a pipeline of pure filters that is configured by data.** The code and exercises here are original, and a "frame" is a small vector of rows of pixels.

## The architecture

```
 camera (impure) ─▶ frame ─▶ filter 1 ─▶ filter 2 ─▶ ... ─▶ renderer ─▶ canvas (impure)
                                ▲           ▲                 ▲
                      settings (data): steps, parameters, renderer key ◀── sliders, buttons (events)
```

- **A frame** is data: a vector of rows, a row is a vector of pixels, a pixel is `[r g b]`. The browser gives you a flat array of bytes; one function turns it into this shape and one turns it back.
- **A filter** is a pure function `frame → frame`. Most filters are really a function of **one pixel**, which `map-pixels` applies to every pixel.
- **The registry** is a map from a keyword to a function that, given the parameters, returns the pixel function: `{:threshold (fn [{:keys [level]}] (fn [px] ...))}`. A filter that has a slider (the level, the amount) is
  simply a filter that reads its parameter from the map.
- **The pipeline** is a vector of steps `[{:filter :grayscale} {:filter :threshold :params {:level 128}}]` and `reduce` applies them one after the other. A **preset** is a name for a pipeline. Order matters: brightness and then invert is not the same as invert and then brightness.
- **The settings** (which steps, which renderer) are state, as in lesson one: events from the UI such as `[:preset :noir]` or `[:param 1 :level 90]` are given to an `update-settings` function.
- **The renderer** is chosen by a key too. The same frame can be drawn as pixels, as ASCII art or as numbers.
- **The stream** of frames is separate from the settings. A frame arrives with the UI events that happened since the last one, the settings are updated, and then the frame is processed with the *current* settings.

This is why changing a filter while the video plays is easy: it is only a change in the data that the next frame sees.

## Exercises
