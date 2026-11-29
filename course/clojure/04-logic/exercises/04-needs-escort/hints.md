**Tools:** `and`, `or` and `not`. They take any number of arguments and short-circuit: they stop as soon as the answer
is known.

```clojure
(and (not false) (or false true))   ; => true
```

## Steps

1. Define the function with its three parameters.
2. The outer expression is an `and`.
3. Its first argument is `(not adult?)`.
4. Its second argument is an `or` of `(< age 8)` and `(< height-cm 110)`.
