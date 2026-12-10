(defn leaderboard [players]
  (mapv :name (sort-by (juxt (comp - :points) :name) players)))
