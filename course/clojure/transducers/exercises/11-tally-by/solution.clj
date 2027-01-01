(defn tally-by [f xs]
  (transduce (map f)
             (completing (fn [m k] (update m k (fnil inc 0))))
             {}
             xs))
