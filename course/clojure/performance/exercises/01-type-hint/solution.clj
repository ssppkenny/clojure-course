(defn total-length [strings]
  (reduce + 0 (map (fn [^String s] (.length s)) strings)))
