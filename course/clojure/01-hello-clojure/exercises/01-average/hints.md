**Tools:** `+` adds, `/` divides. Dividing integers gives a ratio such as `3/2`, but dividing by a
floating-point number such as `2.0` gives a floating-point result.

```clojure
(defn total [a b]
  (+ a b))
(/ 3 2)      ; => 3/2
(/ 3 2.0)    ; => 1.5
```

## Steps

1. Use `defn` with the name `average` and the parameters `[a b]`.
2. Add the two numbers with `+`.
3. Divide the sum by `2.0`, not `2`, so that `(average 1 2)` is `1.5` and not `3/2`.
4. There is no `return`: the division is the last expression, so it is the result.
