(defn trainer-update [state [kind]]
  (case kind
    :start (assoc state :running? true)
    :stop (assoc state :running? false)
    :reset (new-trainer (:data state) (:lr state))
    :tick (if (:running? state)
            (let [m (train-epoch (:model state) (:data state) (:lr state))
                  a (accuracy m (:data state))]
              (-> state
                  (assoc :model m :running? (< a 1.0))
                  (update :epoch inc)
                  (update :history conj a)))
            state)
    state))
