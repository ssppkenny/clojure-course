**Tools:** a sequence built from `cons` and `lazy-seq` has no chunks: each `lazy-seq` produces one more item when it is
asked. `(when-let [s (seq coll)] ...)` returns `nil` (the end) for an empty collection.

```clojure
(defn copy [coll]
  (lazy-seq
    (when-let [s (seq coll)]
      (cons (first s) (copy (rest s))))))
```

## Steps

1. Wrap the body in `lazy-seq`.
2. Inside, `(when-let [s (seq coll)] ...)`.
3. Return `(cons (first s) (unchunk (rest s)))`.
