**Tools:** `reduce-kv`, `reduced`, `get` with a default, `contains?`, `assoc`, `variable?` (defined: true for a keyword that starts with `?`).

```clojure
(reduce-kv (fn [acc k v] (+ acc v)) 0 {:a 1 :b 2})          ; => 3
(reduce (fn [acc x] (if (neg? x) (reduced :stop) (+ acc x))) 0 [1 -1 5])   ; => :stop
```

## Steps

1. Go through the pairs `k v` of the pattern with `reduce-kv`, starting from `bindings`. Each step returns the new bindings, or `(reduced nil)` to stop with a failure.
2. Look up the value of `k` in the fact: `(get fact k ::missing)`. If it is `::missing`, the fact has no such key: fail.
3. If `v` is a variable: if it is not in the bindings yet, `assoc` it; if it is, the old value must equal the fact's value, otherwise fail.
4. Otherwise `v` is a constant: it must be equal to the fact's value, otherwise fail.
