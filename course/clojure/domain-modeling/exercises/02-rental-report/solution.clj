(defn rental-report [riders bikes rentals]
  (mapv (fn [{:keys [rider bike minutes]}]
          {:name (:name (riders rider))
           :model (:model (bikes bike))
           :minutes minutes})
        rentals))
