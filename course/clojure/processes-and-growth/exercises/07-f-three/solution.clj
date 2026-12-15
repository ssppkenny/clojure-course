(defn f-three [n]
  (if (< n 3)
    n
    (loop [a 2, b 1, c 0, i 2]
      (if (= i n)
        a
        (recur (+' a (*' 2 b) (*' 3 c)) a b (inc i))))))
