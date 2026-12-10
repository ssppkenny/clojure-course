(defn index-by-id [items]
  (let [t (transient {})]
    (doseq [item items]
      (assoc! t (:id item) item))
    (persistent! t)))
