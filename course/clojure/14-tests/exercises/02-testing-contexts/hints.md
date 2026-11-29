**Tools:** `(testing "description" assertions...)` groups assertions inside a `deftest`, and the description is shown in
the failure report.

```clojure
(deftest test-math
  (testing "Addition"
    (is (= 4 (+ 2 2))))
  (testing "Subtraction"
    (is (= 0 (- 2 2)))))
```

## Steps

1. Write `(deftest test-counts ...)`.
2. Inside it open `(testing "Counts in stock" ...)`.
3. Add `(is (= 10 (count-of "Moss" items)))` and `(is (nil? (count-of "Rose" items)))`.
