---
id: clojure/two-process-app
title: Two Processes, One Language: Commands as Messages
source: original
requires: [clojure/pure-core-thin-shell, clojure/training-loop]
---
The last chapter of *The ClojureScript Playbook* by Nicolas Modrzyk makes a desktop music visualizer with **Tauri**. A Tauri app is two programs: a **backend** (in Rust) that may touch the computer (files, the sound card), and a **frontend** (here in ClojureScript, running in a web view) that draws the screen.
They are separate processes and cannot share memory; they can only send each other **messages**. That limit turns out to be the best part of the architecture, because it forces everything that crosses the line to be plain data. The code and exercises here are original; both "processes" are Clojure functions, and the
message line between them is a function that only takes and returns data.

## The architecture

```
 FRONTEND (view, state, events)                    │  BACKEND (powers: files, audio)
                                                   │
 [:load "kick.wav"] ─▶ ui-update ─▶ :loading       │
          shell ── invoke :load-track {:name ..} ──┼──▶ command handler ─▶ reads the "disk"
          shell ◀── {:ok track} / {:error msg} ────┼──◀
 [:loaded response] ─▶ ui-update ─▶ :ready         │
 [:frame spectrum] ─▶ analyse ─▶ beat? history ... │
```

- **Commands** are the backend's whole interface: a map from a keyword to a function `args → value`. The frontend cannot call anything else.
- **`invoke`** is the only way across. Its answer is always a map, `{:ok value}` or `{:error message}`. An error is **data**, not an exception that crosses the line. (In real Tauri it is a *promise* that is resolved or rejected.)
- **The frontend is the app of lesson one.** State, events, a pure update, a view. Loading a track is two events: `[:load name]` (sets the status to `:loading`, and the shell sends the command) and `[:loaded response]` (when the answer comes).
- **The shell is the only code that knows both sides.** It handles `[:load ...]` by calling `invoke` and then dispatching `[:loaded ...]`.
- **The data must survive being written and read again**, because it really is sent as text. Keywords, strings, numbers, vectors and maps do. Functions and atoms do not, so never put them in a message.

## Analysing sound frame by frame

Once a track is loaded, the frontend gets a **spectrum** (a vector of magnitudes) many times a second. A **beat** is a moment that is louder than the recent past. For each frame: the *energy* is the sum of the squares of the magnitudes; compare it with the average of
the last few energies; if it is more than 1.3 times that average, it is a beat. Then add the energy to the history, which keeps only the last 5 values. This is again an `update` function of a state and an event, so it is tested without any sound.

## Exercises
