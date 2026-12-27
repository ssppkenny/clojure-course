(defn update-state [state [kind arg]]
  (case kind
    :set-target (assoc state :target arg)
    :tick (let [heating? (< (:temp state) (:target state))]
            (assoc state
                   :heating? heating?
                   :temp (if heating? (inc (:temp state)) (dec (:temp state)))))
    state))
