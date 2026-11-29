(defn top-players [players]
  (->> players
       (sort-by :score)
       reverse
       (take 3)
       (map :name)
       (interpose " | ")
       (apply str)))
