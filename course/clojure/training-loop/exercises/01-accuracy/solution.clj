(defn accuracy [model data]
  (/ (count (filter (fn [[x t]] (= t (predict model x))) data))
     (double (count data))))
