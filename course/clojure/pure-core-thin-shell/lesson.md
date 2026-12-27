---
id: clojure/pure-core-thin-shell
title: The Shape of Every App: Pure Core, Thin Shell
source: original
requires: [clojure/destructuring, clojure/state]
---
Look at ten very different programs: a Pong game, a wall of pulsing tiles, a generative picture, a form, a timer, a chart, a
video filter, a space shooter, a neural network trainer and a music visualizer. They look nothing alike, but built the Clojure way
they share one **shape**. Seeing this shape is more useful than knowing any library, because it tells you where each piece of code
goes before you write it. The ten chapters of *The ClojureScript Playbook* by Nicolas Modrzyk build these ten apps, and this
lesson and the next ten follow the architecture of its chapters, one lesson for each. The code and exercises here are original;
the book is the source of the idea only.

## The shape

```
 events ─────▶ update ─────▶ new state ─────▶ view ─────▶ data ─────▶ shell draws it
   ▲          (pure)                          (pure)                       │
   └──────────────  user, timer, network, sound  ◀─────────────────────────┘
```

- **State** is one piece of plain data (usually a map). The whole truth about the app at one moment.
- **Events** are data too: `[:tick]`, `[:set-target 25]`. They say *what happened*, not what to do.
- **update** is a pure function `(state, event) → new state`. It never draws, never reads the clock, never prints.
- **view** is a pure function `state → data` (for the web: **hiccup**, explained below: a vector that stands for HTML).
- **The shell** is the thin part that is *not* pure: it holds the state in an atom, listens to the world, turns events into calls
  to `update`, and draws what `view` returns. It is a few lines long and it is the same in every app.

Why bother? Because everything that is pure can be tested with a plain `=`, with no browser, no clock and no mouse. A bug in the
rules of your game is found by calling a function with a map and looking at the map that comes back.

## One app: a thermostat

The state says how warm it is, what you want, and whether the heater is on:

```clojure
{:temp 18 :target 21 :heating? false}
```

Two events: `[:set-target n]` changes what you want; `[:tick]` is one minute going by, and then the heater warms the room by one
degree if it is colder than the target, and the room cools by one degree if not.

## Hiccup: a page written as data

The `view` of a web app has to return *something that stands for HTML*. In Clojure that something is **hiccup** (the name comes from the
library that made it popular). A piece of HTML becomes a plain vector, and there are only three rules:

1. The vector starts with a keyword, the **tag**: `:p`, `:div`, `:h1`, `:ul`.
2. Then, if you want, a **map of attributes**: `{:class "big" :id "title"}`.
3. Then the **children**: text, numbers, or more hiccup vectors. They can be nested as deeply as you like.

```clojure
[:p "Hello"]                              ; <p>Hello</p>
[:p {:class "big"} "Hello"]               ; <p class="big">Hello</p>
[:p "Now: " 18]                           ; <p>Now: 18</p>
[:div [:h1 "Title"] [:p "Some text"]]     ; <div><h1>Title</h1><p>Some text</p></div>
```

The comment on each line is the HTML it stands for. The vectors themselves are ordinary data: you can build them with `let`, `if`,
`assoc` and every other function, and you can compare two of them with `=`. That is why a `view` is so easy to test.

```clojure
(defn badge [name online?]
  [:span {:class (if online? "on" "off")} name])

(badge "Ann" true)    ; => [:span {:class "on"} "Ann"]
```

To make many children from a collection, put a `for` (or a `map`) inside the vector:

```clojure
[:ul (for [x ["tea" "milk"]] [:li x])]
; => [:ul ([:li "tea"] [:li "milk"])]       the HTML is <ul><li>tea</li><li>milk</li></ul>
```

Hiccup stays data until the very end. The last step, which belongs to the shell, turns it into HTML text. On the JVM the library
`hiccup2.core` does it: `(str (h/html [:p {:class "x"} "hi"]))` is the string `"<p class=\"x\">hi</p>"`. In the browser the shell does the equivalent and
changes the page. The core never sees any of this: it only returns the vector.

For the thermostat, `view` takes the state and returns hiccup like this:

```clojure
[:div {:class "thermostat"}
  [:p "Now: " 18]
  [:p "Target: " 21]
  [:p {:class "off"} "Idle"]]
```

## Effects: say it, don't do it

A pure function cannot switch a real heater on. But it can say that the heater should switch. The pure part compares the old and the new
state and returns *commands as data*: `[[:heater :on]]`. The shell reads that list and does it. This split (decide in the core, act in the shell)
comes back in lesson 6 as re-frame's "effects", and in lesson 11 as messages between two processes.

## The shell

The shell holds the state in an atom and watches it. Every time the atom changes, the watcher gives the new state to `view` and gives the result to a
`render!` function that draws it. The function that the shell gives back is called `dispatch!`: you call it with an event and the rest happens.

## Exercises
