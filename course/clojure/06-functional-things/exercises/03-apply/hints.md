**Tools:** `(apply f coll)` calls `f` with the items of `coll` as its arguments. `+` and `str` take any number of
arguments.

```clojure
(apply max [3 9 4])         ; => 9, like (max 3 9 4)
(apply str ["a" "b" "c"])   ; => "abc"
```

## Steps

1. `sum-all` is `apply` with `+` and the vector.
2. `glue` is `apply` with `str` and the vector.
3. Both take one parameter, so each is a single line.
