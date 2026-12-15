**Tools:** `(partition 3 1 s)` gives every group of three neighbours, and a function with destructuring can name them.

```clojure
(partition 3 1 [1 2 3 4])    ; => ((1 2 3) (2 3 4))
(map (fn [[a b c]] (+ a b c)) [[1 2 3] [4 5 6]])    ; => (6 15)
```

## Steps

1. Use `(map (fn [[s0 s1 s2]] ...) (partition 3 1 s))`.
2. The numerator is `(* (- s2 s1) (- s2 s1))`, the denominator `(+ s0 (* -2 s1) s2)`.
3. The result is `s2` minus the numerator divided by the denominator.
