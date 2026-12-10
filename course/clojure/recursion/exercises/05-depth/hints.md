**Tools:** `(reduce max 0 numbers)` is the largest number, or 0 when there are none. `inc` adds one.

```clojure
(reduce max 0 [2 5 1])   ; => 5
(reduce max 0 [])        ; => 0
```

## Steps

1. A value that is not `sequential?` has depth 0.
2. For a vector, find the depths of its items with `(map depth x)`.
3. Return one more than the largest: `(inc (reduce max 0 (map depth x)))`.
