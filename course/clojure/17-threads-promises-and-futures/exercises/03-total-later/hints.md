**Tools:** `(future expr ...)` evaluates the expressions in another thread and returns at once. `@f` (or `deref`) gets the
value, waiting if it is not ready. `(apply + (map :total orders))` sums a key over a collection.

```clojure
(def f (future (* 6 7)))
@f      ; => 42
```

## Steps

1. Define `total-later` with one parameter, `orders`.
2. The body is `(future ...)` around the sum.
3. The sum is `(apply + (map :total orders))`.
