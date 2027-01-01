`prime?` is already defined: `(prime? 7)` is true, `(prime? 8)` is false. Write `first-primes`. It takes `n` and returns a **vector** of the first `n` prime numbers, smallest first. You do not know in advance how far you must count, so do not use a fixed range. Describe **all** the numbers from 2 up as an endless sequence, keep the primes, and take `n` of them.

The three pieces, in order: `(iterate inc 2)` for the endless numbers, `filter` to keep the primes, `take` to cut. Each piece is lazy, so the work stops when `n` primes have been found.

```clojure example
(first-primes 10)
; => [2 3 5 7 11 13 17 19 23 29]

(first-primes 0)
; => []

(take 5 (filter prime? (iterate inc 2)))
; => (2 3 5 7 11)
```
