**Tools:** a `long` holds whole numbers up to about 9.2 × 10¹⁸. `*'` multiplies like `*`, but switches to a big integer
instead of throwing when the result gets too large.

```clojure
(*' 9000000000 9000000000)    ; => 81000000000000000000N
```

## Steps

1. Run `(nanos-in-years 1000)` to see the error.
2. Replace `*` with `*'`.
