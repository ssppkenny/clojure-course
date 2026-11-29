**Tools:** `(when (seq coll) ...)` returns `nil` for an empty collection: that ends a lazy sequence. `first` and `rest` take
a collection apart. `lazy-seq` postpones the recursive call.

```clojure
(defn my-copy [coll]
  (when (seq coll)
    (cons (first coll) (lazy-seq (my-copy (rest coll))))))
```

## Steps

1. Define `my-map` with two parameters: `f` and `coll`.
2. Wrap everything in `(when (seq coll) ...)`.
3. Build `(cons (f (first coll)) ...)`.
4. The rest is `(lazy-seq (my-map f (rest coll)))`.
