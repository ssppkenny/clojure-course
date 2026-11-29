(def audit (atom []))

(defn record! [event]
  (swap! audit conj event))

(def ledger (agent {}))

(defn add-entry [entry-name amount]
  (send ledger
        (fn [entries]
          (record! [:add entry-name])
          (assoc entries entry-name amount))))
