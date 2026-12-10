(def account (atom 100 :validator (fn [b] (>= b 0))))

(defn withdraw! [amount]
  (try
    (swap! account - amount)
    (catch IllegalStateException _ :refused)))
