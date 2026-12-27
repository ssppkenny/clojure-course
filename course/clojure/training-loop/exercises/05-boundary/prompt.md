`predict` is defined: `(predict model x)` gives `1` or `0`, where `x` is a vector `[x y]` of two numbers. Write `boundary`: a picture of what the model thinks. It takes a **model** and a number `n` (at least 2) and returns a **vector of `n` strings**, each with `n` characters: the unit square, from 0 to 1 in x and in y, sampled on a grid of `n` × `n` points.

- Row `j` of the picture, counted from the **top** (`j = 0, 1, ...`), has `y = 1 − j/(n−1)`, and column `i` has `x = i/(n−1)`. (Use `(double (dec n))` for the divisor, so that the numbers are doubles.) So the top row is `y = 1` and the bottom row is `y = 0`.
- The character of a cell is `"#"` where `(predict model [x y])` is `1`, and `"."` where it is `0`.

```clojure example
(boundary {:w [1 1] :b -1} 3)
; => ["###" ".##" "..#"]

(boundary {:w [0 0] :b 1} 2)
; => ["##" "##"]
```
