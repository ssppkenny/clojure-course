**Tools:** `reduce` with a start value, `fn` of a model and an example.

```clojure
(reduce (fn [acc x] (+ (* acc 10) x)) 0 [1 2 3])     ; => 123
```

## Steps

1. `(reduce (fn [m example] (learn-one m lr example)) model data)`.
