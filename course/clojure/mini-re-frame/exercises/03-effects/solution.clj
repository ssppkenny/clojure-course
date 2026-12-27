(defn reg-fx [id f]
  (swap! fx-handlers assoc id f))

(defn do-effects! [effects]
  (when-let [db (:db effects)] (reset! app-db db))
  (doseq [[k v] (dissoc effects :db)]
    (if (= k :dispatch)
      (dispatch! v)
      (if-let [f (get @fx-handlers k)]
        (f v)
        (throw (ex-info (str "no effect handler for " k) {}))))))
