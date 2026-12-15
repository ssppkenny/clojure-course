**Tools:** `even?`, `quot` (whole-number division), and `*'`.

```clojure
(quot 7 2)       ; => 3
(*' 3037000500 3037000500)    ; => 9223372037000250000N
```

## Steps

1. Exponent 0: return 1.
2. Even exponent: compute `half` as `(power b (quot n 2))` and return `(*' half half)`.
3. Odd exponent: return `(*' b (power b (dec n)))`.
