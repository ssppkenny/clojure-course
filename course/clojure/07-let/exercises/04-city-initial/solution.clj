(defn city-initial [person]
  (when-let [city (:city person)]
    (str (first city))))
