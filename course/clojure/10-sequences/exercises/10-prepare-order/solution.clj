(defn prepare [order]
  (cond-> order
    (>= (:total order) 100) (assoc :free-shipping true)
    (:express order)        (update :total + 15)
    (:note order)           (assoc :needs-review true)))
