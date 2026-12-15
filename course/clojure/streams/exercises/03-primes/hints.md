**Tools:** `lazy-seq`, `cons`, `remove`, `rem`, and `iterate`.

```clojure
(remove #(zero? (rem % 2)) [1 2 3 4 5])    ; => (1 3 5)
```

## Steps

1. Write `(defn sieve [s] ...)` that returns `(lazy-seq ...)`.
2. Inside, take `p` as `(first s)` and return `(cons p (sieve ...))`.
3. Sieve the rest with the multiples of `p` removed: `(remove #(zero? (rem % p)) (rest s))`.
4. Finally `(def primes (sieve (iterate inc 2)))`.
