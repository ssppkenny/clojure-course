Write `render`. It takes a game **state** (see `initial`) and returns a **vector of strings**: one string for each row of the field, from the top row to the last row. So the vector has `height` strings, and every string has `width` characters.
Each cell is one character:

- `"o"` where the ball is (the cell in the column `(:x ball)` and the row `(:y ball)`);
- `"="` on the **last row**, in the columns under the paddle (from `(:x paddle)` for `(:w paddle)` cells);
- `"."` in every other cell.

If the ball and the paddle are in the same cell, show the ball. The `initial` state has a ball in column 5 of row 2, and a paddle on the columns 6 to 9 of row 5:

```clojure example
(render initial)
; => [".........."
;     ".........."
;     ".....o...."
;     ".........."
;     ".........."
;     "......===="]
```
