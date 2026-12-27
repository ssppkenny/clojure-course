**Tools:** `and`, `>=`, `pos?`, `<=` with three arguments, `assoc-in`, `update`, `if`.

```clojure
(<= 6 8 9)                    ; => true   (is 8 between 6 and 9?)
(assoc-in {:ball {:y 5}} [:ball :y] 4)      ; => {:ball {:y 4}}
(update {:score 0} :score inc)              ; => {:score 1}
```

## Steps

1. The last column of the paddle is `(dec (+ (:x paddle) (:w paddle)))`.
2. `hit?` is `(and (>= y (dec height)) (pos? dy) (<= (:x paddle) x last-column))`.
3. If hit: `(-> state (assoc-in [:ball :y] (- height 2)) (assoc-in [:ball :dy] -1) (update :score inc))`, if not, the state.
4. `check-miss`: the test is the first two parts of `hit?`, and the result is `(assoc state :running? false)`.
