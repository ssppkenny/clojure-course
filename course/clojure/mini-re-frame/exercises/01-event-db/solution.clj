(defn reg-event-db [id handler]
  (swap! db-handlers assoc id handler))

(defn dispatch! [event]
  (let [f (get @db-handlers (first event))]
    (when-not f (throw (ex-info (str "no handler for " (first event)) {:event event})))
    (swap! app-db f event)
    nil))
