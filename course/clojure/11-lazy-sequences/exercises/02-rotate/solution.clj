(defn rotate [n coll]
  (take n (cycle coll)))
