**Tools:** `rest` gives everything but the first item, but as a sequence, not a
vector. `vec` turns a collection into a vector.

```clojure
(rest [1 2 3])        ; => (2 3)
(vec (rest [1 2 3]))  ; => [2 3]
```

## Steps

1. Define `all-but-first-two` with one parameter.
2. Drop the first item with `rest`, and drop another by calling `rest` on that result.
3. Wrap the whole thing in `vec`, so the result is a vector.
