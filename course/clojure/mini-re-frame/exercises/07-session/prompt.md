Everything of the mini re-frame is defined: the db, the events, the effects, the subscriptions and the handlers `tick-fx` and `complete-fx`. `(setup-pomodoro!)` registers them. It registers the events `:start-timer`, `:tick` and `:complete-session`, an effect `:timer` that writes its value into the atom `timer-log`, and the subscriptions `:mode`, `:done` and `:time-display`.
The last subscription calls a function `mmss`, which you write now.

**`mmss`** takes a number of **seconds** and returns a **string** `"MM:SS"`: the minutes and then the seconds, each with **two digits** (padded with a `0` on the left). Use `quot` for the minutes and `mod` for the seconds, and `format` with `"%02d"` to pad.

```clojure example
(mmss 1500)
; => "25:00"

(mmss 65)
; => "01:05"

(mmss 0)
; => "00:00"
```

When `mmss` is right, the checks run a whole timer session through the events and the subscriptions.
