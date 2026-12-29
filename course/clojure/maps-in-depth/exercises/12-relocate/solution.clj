(defn relocate [user city]
  (assoc-in user [:profile :address :city] city))
