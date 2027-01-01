(defn collatz-path [n]
  (conj (vec (take-while #(not= 1 %) (iterate collatz n))) 1))
