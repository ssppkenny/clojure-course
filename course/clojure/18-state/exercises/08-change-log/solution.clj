(def temperature (atom 20))
(def changes (atom []))

(add-watch temperature :recorder
           (fn [_ _ old new]
             (when (not= old new)
               (swap! changes conj [old new]))))
