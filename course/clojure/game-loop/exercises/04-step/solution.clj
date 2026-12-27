(defn step [state]
  (if (:running? state)
    (-> state move-ball bounce-walls bounce-paddle check-miss)
    state))
