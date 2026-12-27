`durations` is defined: a map `{:work 3 :short-break 2 :long-break 4}`, the length of each mode in seconds. Write `complete-fx`, an event handler: it takes **coeffects** `{:db db}` and an event, and returns an **effects map**.

The db has four keys: `:mode` (`:work`, `:short-break` or `:long-break`), `:pomodoros-completed` (a number), `:time-remaining` and `:running?`. A session has just ended. Work out the next mode:

- when a `:work` session ends: `:pomodoros-completed` grows by 1, and the next mode is `:long-break` if the **new** count can be divided by 4 (`(zero? (mod n 4))`), otherwise `:short-break`;
- when any break ends: the next mode is `:work`, and the count stays as it is.

The new db has: the next `:mode`; `:time-remaining` set to the duration of that mode (from `durations`); `:running?` set to `false`; and the (new) count in `:pomodoros-completed`. Return the effects map `{:db new-db :timer :stop}`: the shell will stop its timer.

```clojure example
(complete-fx {:db {:mode :work :pomodoros-completed 0 :time-remaining 0 :running? true}} [:complete-session])
; => {:db
;     {:mode :short-break,
;      :pomodoros-completed 1,
;      :time-remaining 2,
;      :running? false},
;     :timer :stop}

(complete-fx {:db {:mode :work :pomodoros-completed 3 :time-remaining 0 :running? true}} [:complete-session])
; => {:db
;     {:mode :long-break,
;      :pomodoros-completed 4,
;      :time-remaining 4,
;      :running? false},
;     :timer :stop}

(complete-fx {:db {:mode :short-break :pomodoros-completed 1 :time-remaining 0 :running? true}} [:complete-session])
; => {:db
;     {:mode :work,
;      :pomodoros-completed 1,
;      :time-remaining 3,
;      :running? false},
;     :timer :stop}
```
