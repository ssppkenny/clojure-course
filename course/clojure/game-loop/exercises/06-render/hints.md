**Tools:** `for` (twice), `range`, `cond`, `apply str`, `vec`.

```clojure
(apply str (for [x (range 3)] (if (= x 1) "o" ".")))      ; => ".o."
```

## Steps

1. The outer `for` goes over the rows `y`, the inner one over the columns `x`; each makes a character.
2. The conditions, in order: the ball is here; this is the last row and `x` is under the paddle; else `"."`.
3. `(apply str ...)` makes a row, `vec` makes the rows a vector.
