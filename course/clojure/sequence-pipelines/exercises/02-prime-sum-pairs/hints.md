**Tools:** `for` with two names and a `:when`, and `vec` to turn the result into a vector.

```clojure
(for [i [1 2], j [10 20]] (+ i j))    ; => (11 21 12 22)
```

## Steps

1. The first name is `i` over `(range 1 (inc n))`.
2. The second is `j` over `(range 1 i)`.
3. Add `:when (prime? (+ i j))` and return `[i j (+ i j)]`.
