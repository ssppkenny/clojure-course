**Tools:** `(are [x y] (= x y) a1 b1  a2 b2 ...)` is a parameterized test: the template
`(= x y)` is run once for each pair of values that follows.

```clojure
(deftest test-inc
  (are [in out] (= out (inc in))
    0 1
    1 2
    -1 0))
```

## Steps

1. Write `(deftest test-clamp ...)`.
2. Use `(are [lo hi x expected] (= expected (clamp lo hi x)) ...)`.
3. Then add rows of four values: below the range, inside it, above it, and at least one more.
