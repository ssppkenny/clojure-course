(defn index-by-id [items]
  (persistent!
    (reduce (fn [t item] (assoc! t (:id item) item))
            (transient {})
            items)))
