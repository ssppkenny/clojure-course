(defn city-of [user]
  (get-in user [:profile :address :city] "unknown"))
