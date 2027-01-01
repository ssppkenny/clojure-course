(defn batches [n xs]
  (into [] (partition-all n) xs))
