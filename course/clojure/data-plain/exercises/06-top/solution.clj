(defn top-cities [revenue n]
  (->> revenue
       (sort-by val >)
       (take n)
       (mapv key)))
