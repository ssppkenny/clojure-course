(defn orders-per-city [orders]
  (frequencies (map :city orders)))
