(defn longest-run [coll]
  (reduce max 0 (map count (partition-by identity coll))))
