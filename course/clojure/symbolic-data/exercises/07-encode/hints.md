**Tools:** a helper `encode-symbol` that returns the path of one letter, `some` with a set to test membership, and `mapcat`
to join the paths.

```clojure
(some #{:b} [:a :b])    ; => :b
(into [0] [1 1])        ; => [0 1 1]
```

## Steps

1. Write `(defn encode-symbol [sym tree] ...)`: for a leaf, the path is `[]`.
2. Otherwise, if `sym` is in `(tree-symbols (:left tree))`, the path is `0` followed by the path in the left branch; else `1` followed by the path in the right branch.
3. Then `(vec (mapcat #(encode-symbol % tree) message))`.
