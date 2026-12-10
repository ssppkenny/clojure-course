(defn depth [x]
  (if (sequential? x)
    (inc (reduce max 0 (map depth x)))
    0))
