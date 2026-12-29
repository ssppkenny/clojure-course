(defn younger [user years]
  (update-in user [:profile :age] - years))
