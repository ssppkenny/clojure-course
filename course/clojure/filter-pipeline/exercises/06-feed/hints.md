**Tools:** `reductions` with a pair as the state, `reduce`, destructuring `{:keys [frame events]}` and `[s _]`, `rest`, `mapv second`.

```clojure
(rest (reductions (fn [[acc _] x] [(+ acc x) (* 10 (+ acc x))]) [0 nil] [1 2 3]))      ; => ([1 10] [3 30] [6 60])
(mapv second [[1 10] [3 30]])                                                         ; => [10 30]
```

## Steps

1. The state of `reductions` is a pair `[settings output]`, the start is `[settings nil]`.
2. In the function: `s2` is `(reduce update-settings s events)`; the output is `(render (:renderer s2) (apply-pipeline (:steps s2) frame))`; return `[s2 output]`.
3. `(rest ...)` drops the starting pair; `(mapv second ...)` keeps the outputs.
