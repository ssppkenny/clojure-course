(def allowed #{"red" "green" "blue"})

(defn allowed-colour? [colour]
  (contains? allowed colour))
