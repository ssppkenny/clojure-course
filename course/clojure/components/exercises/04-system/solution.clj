(defprotocol Lifecycle
  (start [component])
  (stop [component]))

(def log (atom []))

(defrecord Part [id]
  Lifecycle
  (start [this] (swap! log conj [:start id]) (assoc this :started true))
  (stop [this] (swap! log conj [:stop id]) (assoc this :started false)))

(defn start-order [deps]
  (letfn [(place [order k]
            (if (some #{k} order) order (conj (reduce place order (deps k)) k)))]
    (reduce place [] (keys deps))))

(defn start-system [system deps]
  (reduce (fn [sys k]
            (assoc sys k (start (merge (sys k) (select-keys sys (deps k))))))
          system
          (start-order deps)))

(defn stop-system [system deps]
  (reduce (fn [sys k] (update sys k stop))
          system
          (reverse (start-order deps))))
