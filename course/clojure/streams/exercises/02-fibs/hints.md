**Tools:** `(lazy-cat [0 1] more)` starts with 0 and 1 and delays `more`. `(map + a b)` adds two sequences item by item.

```clojure
(map + [1 2 3] [10 20 30])    ; => (11 22 33)
```

## Steps

1. Start with `(lazy-cat [0 1] ...)`.
2. The rest is `(map + fibs (rest fibs))`: every item added to the next one.
