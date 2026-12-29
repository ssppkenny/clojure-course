(defn only-big [inv n]
  (into {} (filter (fn [[_ v]] (>= v n))) inv))
