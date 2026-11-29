(defn take-calls [n f]
  (vec (take n (repeatedly f))))
