(def charges (atom []))
(def stock (ref 10))
(def receipts (agent []))

(defn charge-card! [amount]
  (swap! charges conj amount))   ; protect this

(defn sell! [qty]
  nil) ; your transaction
