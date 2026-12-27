**Tools:** `for` (twice), `range`, `apply str`, `vec`, `double`, `dec`.

```clojure
(apply str (for [i (range 3)] (if (even? i) "#" ".")))      ; => "#.#"
(/ 1 (double 2))                                            ; => 0.5
```

## Steps

1. `step` is `(/ 1.0 (dec n))`.
2. For each `j`: `y` is `(- 1.0 (* j step))`; for each `i`: `x` is `(* i step)`.
3. The character: `(if (= 1 (predict model [x y])) "#" ".")`.
4. `(apply str ...)` makes a row, and `vec` the vector of rows.
