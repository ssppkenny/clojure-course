(defn tick-fx [{:keys [db]} _]
  (let [t (dec (:time-remaining db))]
    (if (<= t 0)
      {:dispatch [:complete-session]}
      {:db (assoc db :time-remaining t)})))
