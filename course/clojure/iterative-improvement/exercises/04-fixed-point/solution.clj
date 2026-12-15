(defn fixed-point [f start tolerance]
  (->> (iterate f start)
       (partition 2 1)
       (some (fn [[a b]] (when (< (abs (- a b)) tolerance) b)))))
