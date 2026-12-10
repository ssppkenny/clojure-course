**Tools:** `recur` must be the last thing that happens. An accumulator holds the result so far. `*'` multiplies like `*` but
switches to big integers instead of overflowing.

```clojure
(*' 3037000500 3037000500)   ; => 9223372037000250000N
```

## Steps

1. Use `(loop [i n, acc 1] ...)`.
2. When `i` is zero, return `acc`.
3. Otherwise `(recur (dec i) (*' acc i))`.
