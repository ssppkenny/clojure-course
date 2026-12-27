**Tools:** `nth` on a string, `int`, `max`, `min`, `partition`, `apply str`, `mapv`.

```clojure
(nth ".:oO@" 2)                 ; => \o
(int 2.7)                       ; => 2
(partition 2 [1 2 3 4])         ; => ((1 2) (3 4))
```

## Steps

1. `(int (* (- s 0.5) 5))` is the level; `(max 0 (min 4 level))` keeps it in the range.
2. `(nth ".:oO@" level)` is a character; `glyph` returns it.
3. `render-frame`: `(partition cols scales)` gives the rows; for each, `(apply str (map glyph row))`.
