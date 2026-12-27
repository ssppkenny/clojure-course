(defn leaderboard [players n]
  (vec (take n (sort-by :points > players))))
