(defn tally [items]
  (reduce (fn [counts item] (update counts item (fnil inc 0)))
          {}
          items))
