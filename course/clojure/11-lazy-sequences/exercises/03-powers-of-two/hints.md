**Tools:** `(iterate f x)` builds the sequence starting at `x` where each item is
`f` applied to the one before. `#(* 2 %)` doubles a number.

```clojure
(def counting (iterate inc 1))
(take 3 counting)       ; => (1 2 3)
```

## Steps

1. `powers-of-two` is a `def`, not a `defn`.
2. Its value is `(iterate ... 1)`: the first item is `1`.
3. The function doubles: `#(* 2 %)`.
