(defn make-tiles [cols rows size]
  (vec (for [r (range rows) c (range cols)]
         {:col c :row r
          :cx (+ (* c size) (/ size 2.0))
          :cy (+ (* r size) (/ size 2.0))})))
