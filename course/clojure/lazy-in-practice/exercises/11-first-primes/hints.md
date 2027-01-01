**Tools:** `iterate`, `filter`, `take`, `vec`, `prime?` (defined).

```clojure
(take 3 (iterate inc 2))                  ; => (2 3 4)
(take 2 (filter even? (iterate inc 1)))   ; => (2 4)
```

## Steps

1. `(iterate inc 2)`.
2. `(filter prime? ...)`.
3. `(take n ...)`, then `(vec ...)`.
