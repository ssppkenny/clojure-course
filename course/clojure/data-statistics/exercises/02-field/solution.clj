(defn mean-of [field trips]
  (transduce (map field) k/mean trips))
