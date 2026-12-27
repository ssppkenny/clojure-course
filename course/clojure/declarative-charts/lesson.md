---
id: clojure/declarative-charts
title: Declarative Charts: Data Plus a Spec
source: original
requires: [clojure/reactive-ui, clojure/multimethods]
---
Chapter 6 of *The ClojureScript Playbook* by Nicolas Modrzyk uses Recharts, a library of chart components. Nobody who uses Recharts draws a pixel. They write a *description* of the chart: which data, which kind of chart, which
field on which axis, and the library draws it. This is the most important idea of the chapter, and you can see it in the code even if you never use the library: **a chart is a function of two pieces of data, a spec and a data set.**
The code and exercises here are original; the charts are SVG hiccup, made on the JVM.

## What a spec looks like

```clojure
{:type :bar  :y :sales :width 300 :height 100}
{:type :line :y :sales :width 300 :height 100}
```

The data is a vector of rows, as it came from a file or a server: `[{:month "Jan" :sales 40} {:month "Feb" :sales 25} ...]`. The spec does not contain the numbers. It says which key to read, how big to be and what kind of chart to make.

## Why this is a good architecture

- **One data set, many views.** A bar chart, a line chart and a table of the same rows are three specs. Change the data once and they all change.
- **The spec is data**, so it can come from a config file, from a database, or from the user (a drop-down that changes `:type`). A program that reads a spec is a *renderer*.
- **Adding a chart type means adding one method.** The renderer is a **multimethod** that dispatches on `(:type spec)`. The other chart types do not change. An unknown type gets a clear error from the `:default` method.
- **Charts share state in a parent.** Two charts that are "synced" are two views of the same slice of the data. When the user drags a *brush* over one chart, the range is stored in one place and both charts show the same slice.

```
 spec ─┐
       ├─▶ chart-svg (multimethod on :type) ─▶ hiccup [:svg ...] ─▶ page
 data ─┘
```

## Scales

Every chart converts a value in the *domain* (0 to the biggest sales) to a place in the *range* (0 to the height in pixels). A **scale** is a function made by a function:
`(linear [0 100] [0 50])` returns a function that takes 20 and returns 10. A bar chart flips the range, because on a screen `y` grows downwards.

## Exercises
