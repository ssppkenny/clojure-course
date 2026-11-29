**Tools:** `(repeatedly f)` is an infinite lazy sequence of the results of calling `f`
again and again. `vec` makes a vector, and forces the sequence.

```clojure
(vec (take 3 (repeatedly #(rand-int 10))))    ; three random digits
```

## Steps

1. Define `take-calls` with two parameters, `n` and `f`.
2. Take `n` items of `(repeatedly f)`.
3. Wrap that in `vec`: it forces the lazy sequence, so `f` is called now.
