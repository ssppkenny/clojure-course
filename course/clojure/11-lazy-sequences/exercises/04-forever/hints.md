**Tools:** `(cons x s)` is a sequence starting with `x` followed by the sequence `s`. `(lazy-seq expr)` delays evaluating
`expr` until someone asks for the rest. A function can call itself inside `lazy-seq` without recursing for ever.

```clojure
(defn counting-from [n]
  (cons n (lazy-seq (counting-from (inc n)))))
(take 3 (counting-from 5))      ; => (5 6 7)
```

## Steps

1. Define `forever` with one parameter, `x`.
2. Return `(cons x ...)`: the first item is `x`.
3. The rest is `(lazy-seq (forever x))`: the same sequence again, delayed.
