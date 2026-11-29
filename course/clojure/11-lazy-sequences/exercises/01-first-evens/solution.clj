(defn first-evens [n]
  (take n (map #(* 2 %) (iterate inc 1))))
