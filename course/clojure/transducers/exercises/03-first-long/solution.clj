(defn first-long [words n]
  (into [] (comp (filter #(> (count %) 3)) (take n)) words))
