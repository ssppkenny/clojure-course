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
  nil) ; your code

(defn stop-system [system deps]
  nil) ; your code
