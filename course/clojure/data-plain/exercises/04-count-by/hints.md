**Tools:** `frequencies` counts the values in a collection; `map` with a keyword pulls out one field.

```clojure
(frequencies [:a :b :a])    ; => {:a 2, :b 1}
```

## Steps

1. Pull out the cities with `(map :city orders)`.
2. Count them with `frequencies`.
