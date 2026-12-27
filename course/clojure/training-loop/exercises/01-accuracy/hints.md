**Tools:** `filter`, `count`, destructuring `[x t]`, `double`, `/`.

```clojure
(count (filter odd? [1 2 3]))        ; => 2
(/ 3 (double 4))                     ; => 0.75
```

## Steps

1. Keep the examples where `(= t (predict model x))`.
2. `(count ...)` them.
3. Divide by `(double (count data))`.
