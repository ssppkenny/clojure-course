(defn converge [f x tol]
  (->> (iterate f x)
       (partition 2 1)
       (filter (fn [[a b]] (< (abs (- a b)) tol)))
       first
       second))
