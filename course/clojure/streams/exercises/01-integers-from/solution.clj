(defn integers-from [n]
  (cons n (lazy-seq (integers-from (inc n)))))
