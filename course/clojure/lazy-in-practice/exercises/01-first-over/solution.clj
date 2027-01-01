(defn first-over [n xs]
  (first (filter #(> % n) xs)))
