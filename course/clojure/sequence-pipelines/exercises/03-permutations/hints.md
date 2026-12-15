**Tools:** `for` with two names, `remove` with a set to take an item out, and `cons`.

```clojure
(remove #{2} [1 2 3])    ; => (1 3)
```

## Steps

1. If `items` is empty, return `[[]]`.
2. Otherwise, for each `x` in `items`, and each permutation `p` of the others, make `(cons x p)`.
