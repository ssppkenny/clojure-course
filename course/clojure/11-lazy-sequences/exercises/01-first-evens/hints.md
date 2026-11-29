**Tools:** `(iterate f x)` is the infinite sequence `x`, `(f x)`, `(f (f x))`, ...
`map` is lazy, so it can transform an infinite sequence. `take` cuts it to size.

```clojure
(take 3 (map #(* 10 %) (iterate inc 1)))    ; => (10 20 30)
```

## Steps

1. Make the numbers: `(iterate inc 1)`.
2. Double each with `(map #(* 2 %) ...)`: that is still lazy and infinite.
3. Return `(take n ...)` of that.
