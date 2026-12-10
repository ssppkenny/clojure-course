A shift cipher replaces each letter by the letter `n` places further along the alphabet, wrapping round from `z` to `a`.
Write a macro `shift-table` that takes a literal number `n` and expands into a **literal map** from each lowercase
letter to its shifted letter. The map is built once, while the code is compiled; at run time it is just a constant.

```clojure
(macroexpand-1 '(shift-table 1))   ; => {\a \b, \b \c, ... \z \a}
```

Then write `rot13`, which encodes a string with `(shift-table 13)` and leaves every other character (capitals, spaces,
punctuation) unchanged.
