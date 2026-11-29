**Tools:** `(complement f)` returns a function that does the opposite of `f`. `(every-pred p1 p2 ...)` returns a
function that is true when **all** the predicates are true for its argument.

```clojure
(def odd-or-not (complement even?))
(def small-and-even (every-pred even? #(< % 10)))
(small-and-even 4)     ; => true
(small-and-even 14)    ; => false
```

## Steps

1. `not-rainy?` is `def` of `(complement rainy?)`.
2. `nice-day?` is `def` of `(every-pred sunny? warm?)`.
