**Tools:** `iterate`, `map`, `first`, destructuring `(fn [[a b]] ...)`.

```clojure
((fn [[a b]] [b (+ a b)]) [3 5])            ; => [5 8]        one step
(map first [[0 1] [1 1] [1 2]])             ; => (0 1 1)
```

## Steps

1. The step function: `(fn [[a b]] [b (+ a b)])`.
2. The sequence of pairs: `(iterate step [0 1])`.
3. Take the first number of each pair: `(map first pairs)`.
