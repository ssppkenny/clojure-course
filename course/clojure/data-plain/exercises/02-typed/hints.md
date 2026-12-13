**Tools:** `parse-long`, `parse-double` (both give `nil` for `""`), and `update`.

```clojure
(update {:n "5"} :n parse-long)    ; => {:n 5}
```

## Steps

1. Update `:qty` with `parse-long`.
2. Then update `:price` with `parse-double`; `->` chains the two updates.
