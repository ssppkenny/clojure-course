(defn squares [xs]
  (into [] (map #(* % %)) xs))
