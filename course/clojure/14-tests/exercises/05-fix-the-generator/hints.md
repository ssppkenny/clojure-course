**Tools:** `gen/pos-int` generates zero and the positive integers. `gen/s-pos-int` generates strictly positive ones (1 and
up), and `(gen/such-that pred gen)` keeps only the values that pass `pred`. When a property fails, `quick-check` shrinks the
failing case to a small one and reports it.

```clojure
(gen/sample gen/s-pos-int)
(gen/sample (gen/such-that odd? gen/pos-int))
```

## Steps

1. Run `(check-division-identity)` and look at `:pass?` and the `:shrunk` entry: `b` is `0`.
2. Division by zero is the bug in the **test data**, not in the arithmetic.
3. Replace the generator for `b` with `gen/s-pos-int`, or with `(gen/such-that pos? gen/pos-int)`.
