A sensor reports temperatures once a minute. The first readings come in while it warms up and are below 15. Write
`settled`, which drops the warm-up readings and then also drops readings that merely repeat the one before (keep a value
only when it changes). Return a vector. `(settled [3 9 14 18 18 19 19 18])` is `[18 19 18]`.
