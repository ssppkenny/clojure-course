(def charges (atom []))
(def stock (ref 10))
(def receipts (agent []))

(defn charge-card! [amount]
  (io! (swap! charges conj amount)))

(defn sell! [qty]
  (dosync
    (alter stock - qty)
    (send receipts conj qty)))
