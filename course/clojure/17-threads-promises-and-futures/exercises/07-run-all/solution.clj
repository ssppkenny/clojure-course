(defn run-all [jobs]
  (vec (apply pcalls jobs)))
