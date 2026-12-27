---
id: clojure/mini-re-frame
title: A Mini re-frame: Events, Effects and Subscriptions
source: original
requires: [clojure/reactive-ui]
---
When an app grows, "swap the atom from a click handler" stops being enough. Handlers start to call each other, to start timers and to talk to servers, and soon nobody knows who changes what. Chapter 5 of
*The ClojureScript Playbook* by Nicolas Modrzyk answers this with **re-frame**, the library that most big ClojureScript apps use, and builds a mind map and a Pomodoro timer with it. In this lesson you write the
core of re-frame yourself in about thirty lines, and then use it for a Pomodoro timer. The code and exercises here are original.

## The five parts

```
 view ──dispatch [:event args]──▶ event handler (pure) ──▶ effects (data) ──▶ do-effects!
   ▲                                  reads db                  {:db new-db            │
   │                                                             :dispatch [...]       ▼
   └──── subscribe [:query] ◀── derived data ◀── app-db  ◀──     :timer :start}   the shell
```

1. **One `app-db`**: one atom with one map. All of the state.
2. **Events** are vectors: `[:tick]`, `[:set-name "Ann"]`. The first item says what happened.
3. **Event handlers** are pure functions `(coeffects, event) → effects`. They are given the current db (in `{:db db}`) and they return a map of **effects as data**: `{:db new-db}` replaces the db, `{:dispatch [:other]}` sends a follow-up event, and `{:timer :start}` is
   *any effect that you have registered*. Nothing is done inside the handler.
4. **Effect handlers** do the real work: change the db, start a timer, write to storage. There are only a few of them, and they are the only impure code of the app. You can replace them in a test with ones that write into a vector.
5. **Subscriptions** are derived data: functions from the db to what a view needs (`:time-display` gives `"24:59"` from the number of seconds). A view asks for them and never looks into the db itself.

Why is this better than handlers that swap atoms? The flow is always the same, so you can **log every event**, **replay them** to find a bug, and **test a handler** with a map in and a map out. And a handler that says
`{:timer :start}` instead of starting a timer is a handler that you can test without waiting for a clock.

## The Pomodoro timer

You work for 25 minutes, then rest for 5, and after four work sessions you rest for 15. The state is `{:mode :work :time-remaining 1500 :running? false :pomodoros-completed 0}`. Events: `:start-timer`, `:tick` (the shell sends one every second while running)
and `:complete-session`, which a tick sends when the time is up. The exercises use short times (3, 2 and 4 seconds) to keep the tests small.

## Exercises
