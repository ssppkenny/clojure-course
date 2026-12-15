**Tools:** `flatten`, `filter`, `map` and `reduce`, in a `->>` pipeline.

```clojure
(flatten [1 [2 [3]]])    ; => (1 2 3)
```

## Steps

1. Flatten the structure first.
2. Keep the odd numbers, square them, and add them up with `(reduce +)`.
