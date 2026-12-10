(def account (atom 100))

(defn withdraw! [amount]
  (swap! account - amount))
