(defn diffs [xs]
  (mapv - (rest xs) xs))
