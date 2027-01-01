**Tools:** `volatile!`, `vswap!`, `let`, `fn` with several arities.

```clojure
(let [v (volatile! 0)]
  (vswap! v + 3)
  (vswap! v + 4)
  @v)                               ; => 7        @ reads the value
```

## Steps

1. `(defn running-sum [] (fn [rf] (let [total (volatile! 0)] (fn ...))))`.
2. The arities `[]` and `[result]` are as before.
3. The arity `[result x]`: `(rf result (vswap! total + x))`.
