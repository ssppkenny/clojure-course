(defn parking-fee [member? hours]
  (cond
    member? 0.0
    (< hours 2.0) 3.0
    (< hours 5.0) 8.0
    :else (* 2.5 hours)))
