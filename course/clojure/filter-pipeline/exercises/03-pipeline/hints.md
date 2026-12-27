**Tools:** `reduce` with a start value, destructuring `{:keys [filter params]}`, `get`, `when-not`, `throw`.

```clojure
(reduce (fn [acc f] (f acc)) 1 [inc #(* % 10)])        ; => 20
```

## Steps

1. `(reduce (fn [frame step] ...) frame steps)`: the frame is the accumulator.
2. In the function: `make` is `(get filters (:filter step))`; throw if it is `nil`.
3. Return `(map-pixels (make (:params step)) frame)`.
