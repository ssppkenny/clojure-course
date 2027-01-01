Write `converge`. It takes `f` (a function from a number to a number), `x` (a starting number) and `tol` (a small positive number). Apply `f` again and again to `x`: `x`, `(f x)`, `(f (f x))`, ... Return the **first value that is within `tol` of the value just before it** (the absolute difference is less than `tol`). If `f` never settles, the function never returns: that is the nature of the problem.

Three lazy tools, joined: `(iterate f x)` gives the endless values. `(partition 2 1 values)` gives **each value together with the next one**, as pairs `(a b)`. `filter` keeps the pairs where `(abs (- a b))` is less than `tol`, `first` takes the first such pair, and `second` gives its later value.

```clojure example
(converge #(/ % 2) 1.0 0.001)
; => 9.765625E-4

(converge identity 5 0.1)
; => 5

(take 3 (partition 2 1 (iterate #(/ % 2) 1.0)))
; => ((1.0 0.5) (0.5 0.25) (0.25 0.125))
```
