**Tools:** `(update m k f)` returns a new map where the value at `k` is replaced by `(f old-value)`. `update-in` does
the same for a nested value, with a vector of keys as the path.

```clojure
(update {:n 1} :n inc)                ; => {:n 2}
(update-in {:a {:n 1}} [:a :n] inc)   ; => {:a {:n 2}}
```

## Steps

1. `bump-count` is `(update stats :count inc)`.
2. `bump-visits` is `(update-in place [:stats :visits] inc)`.
