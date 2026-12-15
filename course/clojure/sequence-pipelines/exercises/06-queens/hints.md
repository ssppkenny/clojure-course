**Tools:** `reduce` over the columns `(range n)`, starting with `[[]]` (one empty solution). Each step makes new solutions with a
`for`.

```clojure
(reduce (fn [acc _] (for [a acc, x [0 1]] (conj a x))) [[]] (range 2))
; => ([0 0] [0 1] [1 0] [1 1])
```

## Steps

1. Start `reduce` with `[[]]`, and use `(range n)` as the collection (the column number itself is not needed).
2. For each solution `placed` and each `row` in `(range n)` with `(safe? placed row)`, make `(conj placed row)`.
