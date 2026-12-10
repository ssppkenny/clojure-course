(defn withdraw [balance amount]
  (if (> amount balance)
    (throw (ex-info "insufficient funds" {:short-by (- amount balance)}))
    (- balance amount)))
