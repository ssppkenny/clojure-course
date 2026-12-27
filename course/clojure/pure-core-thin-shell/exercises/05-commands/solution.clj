(defn commands [old new]
  (if (= (:heating? old) (:heating? new))
    []
    [[:heater (if (:heating? new) :on :off)]]))
