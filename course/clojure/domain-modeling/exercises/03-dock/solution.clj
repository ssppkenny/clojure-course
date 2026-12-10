(defn dock [state bike-id station-id]
  (-> state
      (update-in [:stations station-id :bikes] conj bike-id)
      (assoc-in [:bikes bike-id :status] :docked)
      (assoc-in [:bikes bike-id :station] station-id)))
