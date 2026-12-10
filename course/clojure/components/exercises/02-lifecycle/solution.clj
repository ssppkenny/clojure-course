(defprotocol Lifecycle
  (start [component])
  (stop [component]))

(defrecord Counter [name hits]
  Lifecycle
  (start [this] (assoc this :hits (atom 0)))
  (stop [this] (assoc this :hits nil)))

(defn hit! [c]
  (swap! (:hits c) inc))

(defn running? [c]
  (some? (:hits c)))
