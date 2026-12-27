**Tools:** `case`, `max`, `min`, `assoc-in`.

```clojure
(max 0 (min 6 (+ 6 1)))        ; => 6
(case :up :left 1 :right 2 0)  ; => 0
```

## Steps

1. A helper `move` that takes `d` and returns `(assoc-in state [:paddle :x] (max 0 (min (- width w) (+ x d))))`.
2. `(case input :left (move -1) :right (move 1) state)`.
