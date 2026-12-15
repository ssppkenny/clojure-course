(defn prime-sum-pairs [n]
  (vec (for [i (range 1 (inc n))
             j (range 1 i)
             :when (prime? (+ i j))]
         [i j (+ i j)])))
