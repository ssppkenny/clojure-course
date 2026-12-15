**Tools:** `lazy-seq`, `cons`, `first`, `rest`, and `when-let` with `seq` to stop at the end.

```clojure
(when-let [s (seq [])] :not-reached)    ; => nil
```

## Steps

1. Return `(lazy-seq ...)`.
2. Inside, `(when-let [s (seq s)] ...)` stops when there is nothing left.
3. Otherwise `(cons (first s) (unchunk (rest s)))`.
