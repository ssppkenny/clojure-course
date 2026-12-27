**Tools:** `and`, `>=`, `count`, `reduce`, `/`, `double`, `>`.

```clojure
(/ (reduce + [1 2 3]) (double (count [1 2 3])))      ; => 2.0
(and false (/ 1 0))                                  ; => false  (and stops at the first false)
```

## Steps

1. The first test: `(>= (count history) 3)`.
2. The average is `(/ (reduce + history) (double (count history)))`.
3. `(> energy (* 1.3 average))`.
4. Join them with `and`, so the average is not computed for an empty history.
