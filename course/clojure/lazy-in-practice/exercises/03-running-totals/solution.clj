(defn running-totals [xs]
  (vec (rest (reductions + 0 xs))))
