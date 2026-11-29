(defn half [n]
  {:pre [(number? n) (even? n)]}
  (/ n 2))
