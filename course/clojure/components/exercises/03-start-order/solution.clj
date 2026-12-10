(defn start-order [deps]
  (letfn [(place [order k]
            (if (some #{k} order)
              order
              (conj (reduce place order (deps k)) k)))]
    (reduce place [] (keys deps))))
