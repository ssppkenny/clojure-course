**Tools:** `(loop [name start ...] body)` sets up the values, and `(recur new-values ...)` jumps back with new ones. An
accumulator carries the result built so far. `conj` adds to the end of a vector.

```clojure
(loop [i 3, acc []]
  (if (zero? i) acc (recur (dec i) (conj acc i))))   ; => [3 2 1]
```

## Steps

1. Run `(count (countdown 200000))` to see the `StackOverflowError`.
2. Use `(loop [i n, acc []] ...)`.
3. When `i` is zero, return `acc`. Otherwise `(recur (dec i) (conj acc i))`.
