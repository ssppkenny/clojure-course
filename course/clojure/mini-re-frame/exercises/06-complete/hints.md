**Tools:** destructuring, `let`, `cond`, `mod`, `zero?`, `inc`, `assoc`.

```clojure
(mod 8 4)                      ; => 0
(durations :long-break)        ; => 4
```

## Steps

1. `done` is `(inc pomodoros-completed)` when the mode is `:work`, otherwise the same count.
2. `next-mode`: `(cond (not= mode :work) :work (zero? (mod done 4)) :long-break :else :short-break)`.
3. `(assoc db :mode next-mode :time-remaining (durations next-mode) :running? false :pomodoros-completed done)`.
4. Wrap it as `{:db ... :timer :stop}`.
