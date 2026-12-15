**Tools:** `iterate` makes the endless sequence of guesses, `filter` keeps the good ones, and `first` takes the first.

```clojure
(first (filter even? (iterate inc 1)))    ; => 2
```

## Steps

1. Make the guesses with `(iterate #(improve-guess x %) 1.0)`.
2. Keep those where `(good-enough? x guess)` is true.
3. Take the first one.
