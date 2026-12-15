(defn stream-limit [s tolerance]
  (some (fn [[a b]] (when (< (abs (- a b)) tolerance) b))
        (partition 2 1 s)))
