(defn forever [x]
  (cons x (lazy-seq (forever x))))
