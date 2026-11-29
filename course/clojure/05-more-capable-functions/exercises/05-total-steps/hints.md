**Tools:** `loop` binds starting values, and `recur` jumps back to the `loop` with new values. `empty?` tests for an
empty collection. `first` and `rest` take a collection apart.

```clojure
(defn count-up [items]
  (loop [items items n 0]
    (if (empty? items)
      n
      (recur (rest items) (inc n)))))
```

## Steps

1. Define `total-steps` with one parameter, `days`.
2. Start a `loop` binding `days` to `days` and `total` to `0`.
3. If `(empty? days)` the answer is `total`.
4. Otherwise `recur` with `(rest days)` and the total plus `(:steps (first days))`.
