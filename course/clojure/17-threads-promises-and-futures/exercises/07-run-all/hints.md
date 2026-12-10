**Tools:** `(pcalls f1 f2 ...)` calls the functions in parallel and returns a sequence of their results, in order. `apply`
passes a collection of functions as separate arguments.

```clojure
(pcalls (fn [] 1) (fn [] 2))    ; => (1 2)
```

## Steps

1. Replace the `mapv` with `(apply pcalls jobs)`.
2. Wrap it in `vec` to return a vector.
