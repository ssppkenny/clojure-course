**Tools:** `(partition 2 bindings)` gives the `[name value]` pairs, and `reduce` can thread the environment through them.

```clojure
(partition 2 '[x 1 y 2])    ; => ((x 1) (y 2))
(reduce (fn [m [k v]] (assoc m k v)) {} [[:a 1] [:b 2]])    ; => {:a 1, :b 2}
```

## Steps

1. The clause is `let [bindings body] more`.
2. Reduce over `(partition 2 bindings)`, starting from `env`.
3. For each `[name value]`, add `name` to the environment with `(evaluate value e)`, where `e` is the environment so far.
4. Evaluate `body` in the result.
