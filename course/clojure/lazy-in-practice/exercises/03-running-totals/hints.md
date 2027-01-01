**Tools:** `reductions`, `rest`, `vec`.

```clojure
(reductions + 0 [5 5])            ; => (0 5 10)
(rest '(0 5 10))                  ; => (5 10)
(rest '(0))                       ; => ()
```

## Steps

1. `(reductions + 0 xs)` starts with the `0` and then has one total per item.
2. `(rest ...)` removes that first `0`.
3. `(vec ...)` makes the vector.
