**Tools:** `cond`, `first` and `rest`. Three cases: the amount is exactly 0 (one way), the amount is negative or there are
no coins (no way), otherwise add the ways **without** the first coin to the ways **with** it.

```clojure
(rest [5 2 1])    ; => (2 1)
```

## Steps

1. Amount 0: return 1.
2. Amount below 0, or no coins left: return 0.
3. Otherwise add `(count-change amount (rest coins))` and `(count-change (- amount (first coins)) coins)`.
