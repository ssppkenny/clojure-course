Write two functions.

**`glyph`** takes a scale (a number, usually between 0.5 and 1.5) and returns **one character** (a Clojure character, written `\o`). Work like this: take `(scale − 0.5) × 5`, cut off the decimals with `int`, keep the number between 0 and 4 (`(max 0 (min 4 n))`), and use it as the position in the string `".:oO@"` (`(nth ".:oO@" n)`). So small scales are dots and big ones are `@`.

**`render-frame`** takes a **vector of scales** (numbers) and a number of columns `cols`, and returns a **vector of strings**, one for each row. The first `cols` scales make the first row, the next `cols` the second row, and so on. Each scale becomes its `glyph`, and the glyphs of a row are joined into one string.

```clojure example
(glyph 0.5)
; => \.

(glyph 1.0)
; => \o

(glyph 1.5)
; => \@

(render-frame [0.5 1.0 1.5 1.5 1.0 0.5] 3)
; => [".o@" "@o."]
```
