**Tools:** `offer!` returns `true` if the value was accepted and `nil` if not.
`remove` drops the items for which a test is true. `vec` makes a vector.

```clojure
(remove even? [1 2 3 4])                  ; => (1 3)
(remove (fn [x] (> x 2)) [1 2 3 4])       ; => (1 2)
```

## Steps

1. The result is a selection of `items`, so start with `remove`.
2. Write a test function that offers one item to `c`.
3. Accepted items give `true` and are removed. Wrap everything in `vec`.

`doseq` won't work here, because it always returns `nil`.
