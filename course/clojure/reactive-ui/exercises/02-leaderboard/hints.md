**Tools:** `sort-by` with `>` as the comparison, `take`, `vec`.

```clojure
(sort-by :n > [{:n 1} {:n 3} {:n 2}])       ; => ({:n 3} {:n 2} {:n 1})
(take 2 [1 2 3])                            ; => (1 2)
```

## Steps

1. `(sort-by :points > players)` puts the best first.
2. `(take n ...)` keeps `n` of them (or fewer if there are fewer).
3. `vec` makes the result a vector.
