**Tools:** `(filter pred coll)` returns the items for which `pred` is truthy. `(some pred coll)` returns the first truthy
result of `pred`, or `nil`.

```clojure
(filter even? [1 2 3 4])    ; => (2 4)
(some even? [1 3 4])        ; => true
(some even? [1 3 5])        ; => nil
```

## Steps

1. `warm-days` is `(filter warm? temps)`.
2. `any-warm?` is `(some warm? temps)`.
3. Both take one parameter, the collection of temperatures.
