(defn sum-odd-squares [tree]
  (->> (flatten tree)
       (filter odd?)
       (map #(* % %))
       (reduce +)))
