(defn reg-event-fx [id f]
  (swap! handlers assoc id f))

(defn reg-event-db [id f]
  (reg-event-fx id (fn [{:keys [db]} event] {:db (f db event)})))

(defn dispatch! [event]
  (let [f (get @handlers (first event))]
    (when-not f (throw (ex-info (str "no handler for " (first event)) {:event event})))
    (do-effects! (f {:db @app-db} event))
    nil))
