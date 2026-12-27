---
id: clojure/reactive-ui
title: Reactive UI: Components Are Functions of an Atom
source: original
requires: [clojure/pure-core-thin-shell]
---
Chapter 4 of *The ClojureScript Playbook* by Nicolas Modrzyk builds user interfaces with Reagent, a library for React. Reagent is famous for being small, and the reason
is its architecture: **the UI is a function of the data in an atom**. You do not tell the page what to change. You change the atom, and the page is drawn again from the new data. The code and exercises here are original, and they run on
the JVM: in this lesson you also write a small version of the part of Reagent that makes it work, so that it stops being magic.

## Three ideas

1. **State lives in an atom.** A list of players, the text of a form, the page you are on. One place, plain data.
2. **A component is a function that returns hiccup.** `(defn player-card [p] [:div ...])`. It has no memory of its own, so given the same data it returns the same hiccup.
3. **Components nest by putting the function in the head of a vector.** In Reagent you write `[player-card p]`, not `(player-card p)`. The vector is *data that says* "call `player-card` with `p`", and the
   library calls it when it needs to, and does it again when the atom changes.

```
 atom ──watch──▶ re-render ──▶ [root state] ──expand──▶ plain hiccup ──▶ HTML (or the DOM)
   ▲                                                                        │
   └──────────── event handlers: (swap! atom ...) ◀────── clicks and typing ┘
```

## Derived data is not stored

A leaderboard (the top two players) can always be computed from the list of players. Do not keep it in a second atom, where it can get out of date. Write a function from the players to
the top two, and call it in the view. When a thing can be computed, compute it.

## Forms: the atom holds the text

A form is a part of the UI where the user changes the data. The standard way is a **controlled** input: its text comes from the atom, and typing writes into the atom. Whether the form is
valid is a function of the text, and the "Add" button is **disabled** when it is not. No rule is written twice: one function says what the errors are, the view shows them, and the submit handler checks the same function.

## Exercises
