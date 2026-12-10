(defn deep-sum [x]
  (if (sequential? x)
    (reduce + 0 (map deep-sum x))
    x))
