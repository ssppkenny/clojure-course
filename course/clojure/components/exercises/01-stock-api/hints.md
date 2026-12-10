**Tools:** the check and the update must happen in **one** `swap!`, or two threads could both see enough stock and both take
it. `(swap-vals! a f)` works like `swap!` but returns `[old new]`, so you can tell afterwards whether your function changed
anything.

```clojure
(def a (atom 3))
(swap-vals! a #(if (pos? %) (dec %) %))    ; => [3 2]
```

## Steps

1. `add-stock!` is `(swap! (:items s) update item (fnil + 0) n)`.
2. `stock` is `@(:items s)`.
3. In `take-stock!`, use `swap-vals!` with a function that subtracts only when `(>= (get m item 0) n)`, and returns `m` unchanged otherwise.
4. Compare the old and new values: if they differ, return `:ok`, otherwise `:not-enough`.
