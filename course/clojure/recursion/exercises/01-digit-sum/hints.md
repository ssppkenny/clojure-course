**Tools:** `(rem n 10)` is the last digit of `n`, and `(quot n 10)` is `n` without its last digit.

```clojure
(rem 1234 10)     ; => 4
(quot 1234 10)    ; => 123
```

## Steps

1. Base case: when `(< n 10)`, return `n`.
2. Step: the last digit plus the digit sum of the rest.
3. That is `(+ (rem n 10) (digit-sum (quot n 10)))`.
