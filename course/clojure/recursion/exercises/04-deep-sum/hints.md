**Tools:** `(sequential? x)` is true for vectors, lists and sequences. `map` applies your function to each child, and
`(reduce + 0 ...)` adds up the results, giving 0 for none.

```clojure
(sequential? [1 2])   ; => true
(sequential? 3)       ; => false
```

## Steps

1. If `x` is not sequential, it is a number: return it.
2. Otherwise sum the deep sums of its children.
3. That is `(reduce + 0 (map deep-sum x))`.
