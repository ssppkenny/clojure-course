**Tools:** `(cons x more)` puts `x` in front of a sequence, and `(lazy-seq ...)` delays the code inside it until the
sequence is read.

```clojure
(cons 1 (lazy-seq nil))    ; => (1)
```

## Steps

1. Return `(cons n ...)`.
2. The rest is `(lazy-seq (integers-from (inc n)))`.
