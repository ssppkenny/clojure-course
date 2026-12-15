**Tools:** `reductions` gives running totals. `(cycle [4.0 -4.0])` repeats 4.0, -4.0, 4.0, ... without end, and
`(iterate #(+ % 2) 1)` gives the odd numbers 1, 3, 5, ...

```clojure
(reductions + [1 2 3])        ; => (1 3 6)
(map / [8 8 8] [1 2 4])       ; => (8 4 2)
```

## Steps

1. The terms are `(map / (cycle [4.0 -4.0]) (iterate #(+ % 2) 1))`.
2. Pass them to `(reductions + ...)`.
