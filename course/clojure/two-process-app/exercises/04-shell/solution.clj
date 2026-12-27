(defn handle! [app event]
  (swap! app ui-update event)
  (when (= :load (first event))
    (swap! app ui-update [:loaded (invoke :load-track {:name (second event)})]))
  nil)
