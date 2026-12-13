**Tools:** `k/mean`, `k/standard-deviation-p`, `filterv` and `abs`.

```clojure
(abs (- 3 10))    ; => 7
```

## Steps

1. In a `let`, compute the mean `m` and the standard deviation `sd`.
2. Keep the values where `(> (abs (- x m)) (* 2 sd))`.
