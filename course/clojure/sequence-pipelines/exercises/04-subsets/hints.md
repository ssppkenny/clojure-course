**Tools:** `concat`, `map`, `first`, `rest`. Each subset of the rest appears twice: as it is, and with the first item added.

```clojure
(map #(cons 0 %) [[1] [2]])    ; => ((0 1) (0 2))
```

## Steps

1. If `items` is empty, the only subset is the empty one: return `[[]]`.
2. Get the subsets of `(rest items)` in a `let`.
3. Return those, followed by the same ones with `(first items)` added in front.
