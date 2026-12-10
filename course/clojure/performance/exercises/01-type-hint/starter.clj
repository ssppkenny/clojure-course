(defn total-length [strings]
  (reduce + 0 (map (fn [s] (.length s)) strings)))
