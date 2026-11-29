(def stock (ref {}))
(def total-qty (ref 0))

(defn receive [item qty]
  (dosync
    (alter stock update item (fnil + 0) qty)
    (alter total-qty + qty)))
