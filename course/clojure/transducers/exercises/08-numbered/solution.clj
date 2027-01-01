(defn numbered [xs]
  (into {} (map-indexed (fn [i x] [(inc i) x])) xs))
