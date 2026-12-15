**Tools:** `sort-by` with `tree-weight` keeps the trees ordered, and destructuring `[a b & more]` takes the two lightest.

```clojure
(let [[a b & more] [1 2 3 4]] [a b more])    ; => [1 2 (3 4)]
```

## Steps

1. Make the leaves: `(map (fn [[s w]] (make-leaf s w)) pairs)`, sorted with `(sort-by tree-weight ...)`.
2. Loop on the sorted trees. When only one is left, return it.
3. Otherwise merge the first two with `make-node`, put the result back among the rest, sort again, and `recur`.
