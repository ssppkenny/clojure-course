**Tools:** destructuring a vector in the arguments `[[d0 d1] [r0 r1]]`, `fn`, `double`.

```clojure
(defn adder [n] (fn [x] (+ x n)))
((adder 5) 10)                       ; => 15
(let [[a b] [3 9]] (- b a))          ; => 6
```

## Steps

1. Take the four numbers out of the two vectors in the argument list.
2. Return `(fn [v] ...)`.
3. The fraction of the way is `(/ (- v d0) (double (- d1 d0)))`.
4. The answer is `r0` plus that fraction of `(- r1 r0)`.
