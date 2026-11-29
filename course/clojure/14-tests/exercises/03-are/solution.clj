(defn clamp [lo hi x]
  (max lo (min hi x)))

(deftest test-clamp
  (are [lo hi x expected] (= expected (clamp lo hi x))
    0 10 -5 0
    0 10 5 5
    0 10 15 10
    0 10 0 0
    0 10 10 10))
