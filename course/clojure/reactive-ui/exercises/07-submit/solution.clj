(defn submit [db]
  (if (empty? (errors (:form db)))
    (-> db
        (update :players conj (:form db))
        (assoc :form empty-form))
    db))
