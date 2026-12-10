(defrecord Station [id name capacity bikes])

(defn make-station [id name & {:keys [capacity bikes] :or {capacity 10 bikes #{}}}]
  (when (> (count bikes) capacity)
    (throw (ex-info "station over capacity" {:id id})))
  (->Station id name capacity bikes))
