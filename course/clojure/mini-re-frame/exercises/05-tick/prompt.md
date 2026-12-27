The state of a timer is a map with the key `:time-remaining` (the seconds left, a number) and possibly others, which you must keep. Write `tick-fx`, an **event handler** in the `reg-event-fx` style: it takes **coeffects**, a map `{:db db}`, and the event (a vector), and returns an **effects map**.

One second passes. Work out the seconds left after it: `:time-remaining` minus 1.

- If that is **more than 0**: return `{:db new-db}`, where `new-db` is the db with `:time-remaining` set to the smaller number.
- If it is **0 or less**: the session is over. Return only `{:dispatch [:complete-session]}`: no `:db` key at all.

```clojure example
(tick-fx {:db {:mode :work :time-remaining 3}} [:tick])
; => {:db {:mode :work, :time-remaining 2}}

(tick-fx {:db {:mode :work :time-remaining 1}} [:tick])
; => {:dispatch [:complete-session]}
```
