(def tickets (atom 0))

(defn sell! []
  (swap! tickets inc))
