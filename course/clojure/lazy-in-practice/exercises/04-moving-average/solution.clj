(defn moving-average [n xs]
  (mapv (fn [w] (/ (reduce + w) (double n)))
        (partition n 1 xs)))
