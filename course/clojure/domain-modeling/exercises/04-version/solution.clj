(defrecord Version [major minor patch]
  Comparable
  (compareTo [this other]
    (compare [major minor patch]
             [(:major other) (:minor other) (:patch other)])))

(defn latest [versions]
  (last (sort versions)))
