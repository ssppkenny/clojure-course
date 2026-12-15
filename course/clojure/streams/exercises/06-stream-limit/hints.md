**Tools:** `partition 2 1` and `some`, as in `fixed-point`. Two items that differ by less than `tol` have
`(< (abs (- a b)) tol)`.

```clojure
(some #(when (even? %) (* % 100)) [1 3 4 5])    ; => 400
```

## Steps

1. Pair up neighbours with `(partition 2 1 s)`.
2. Find the first pair whose difference is below `tolerance`, and give back its second item.
