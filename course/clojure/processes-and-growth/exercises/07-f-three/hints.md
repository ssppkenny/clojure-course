**Tools:** a `loop` with three numbers holding `f(i)`, `f(i-1)` and `f(i-2)`, and a counter `i`.

```clojure
(+' 9223372036854775807 1)    ; => 9223372036854775808N
```

## Steps

1. If `n` is below 3, return `n`.
2. Start the loop at `i` = 2 with `a` = 2, `b` = 1 and `c` = 0.
3. When `i` equals `n`, return `a`. Otherwise `recur` with `(+' a (*' 2 b) (*' 3 c))`, `a`, `b` and `(inc i)`.
