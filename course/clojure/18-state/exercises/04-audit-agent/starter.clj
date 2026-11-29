(def audit (atom []))

(defn record! [event]
  (swap! audit conj event))

;; your code: ledger and add-entry
