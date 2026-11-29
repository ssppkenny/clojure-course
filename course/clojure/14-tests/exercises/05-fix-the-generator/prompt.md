This property says that for whole numbers `a` and `b`, `a` equals `b` times the quotient plus the remainder. It fails:
`gen/pos-int` also generates **zero**, so the test divides by zero. Run `(check-division-identity)` to see the failure (it
names the smallest failing case), and fix the **generator** for `b` so the property is tested only with numbers that make
sense.
