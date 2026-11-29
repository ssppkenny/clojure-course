`announce-all` should print each item of a collection on its own line, right away.
It prints nothing: `map` is lazy, so the `println`s never run. Fix it, so
`(announce-all [1 2 3])` prints `1`, `2` and `3` on separate lines.
