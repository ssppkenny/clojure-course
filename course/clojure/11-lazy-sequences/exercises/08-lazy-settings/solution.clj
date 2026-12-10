(def loads (atom 0))

(defn load-settings []
  (swap! loads inc)
  {:theme :dark :font-size 14})

(def settings (delay (load-settings)))

(defn theme []
  (:theme @settings))
