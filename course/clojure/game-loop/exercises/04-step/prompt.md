Write `step`. It takes a game **state** (see `initial`) and returns the state of the next moment. The four rules of the game are defined: `move-ball`, `bounce-walls`, `bounce-paddle` and `check-miss`, each a function from a state to a state.

- If `:running?` is `false`, return the state as it is: a game that is over does not move.
- Otherwise pass the state through the four rules in this order, with `->`: move, walls, paddle, miss.

The examples show only some keys of the result:

```clojure example
(select-keys (step initial) [:ball :score :running?])
; => {:ball {:x 6, :y 3, :dx 1, :dy 1}, :score 0, :running? true}

(select-keys (step (assoc initial :running? false)) [:ball :running?])
; => {:ball {:x 5, :y 2, :dx 1, :dy 1}, :running? false}

(select-keys (step (assoc initial :ball {:x 8 :y 4 :dx 1 :dy 1})) [:ball :score :running?])
; => {:ball {:x 9, :y 4, :dx 1, :dy -1}, :score 1, :running? true}

(select-keys (step (assoc initial :ball {:x 1 :y 4 :dx 1 :dy 1})) [:ball :score :running?])
; => {:ball {:x 2, :y 5, :dx 1, :dy 1}, :score 0, :running? false}
```
