**Tools:** `(deftest name body...)` defines a test, and `(is expression)` asserts that the expression is truthy. A test
can contain several assertions. Check the **specific** thing: it is the broken versions of the code that your test has
to catch.

```clojure
(deftest test-arithmetic
  (is (= 4 (+ 2 2)))
  (is (nil? (first []))))
```

## Steps

1. Write `(deftest test-finding ...)`.
2. First assertion: `(is (not (nil? (find-by-name "Moss" items))))`. Or compare the name you get back with `"Moss"`: that catches more.
3. Second assertion: `(is (nil? (find-by-name "Rose" items)))`.
