Write `glyph`, which turns a scale into one character: take `(scale − 0.5) × 5`, cut off the decimals with `int`, keep it between 0 and 4, and use it as the index into the string `".:oO@"`. Then write `render-frame`,
which takes a vector of scales and the number of columns and returns a vector of strings, one for each row, made of the glyphs.
