(defn reg-sub [id f]
  (swap! sub-handlers assoc id f))

(defn subscribe [query]
  (let [f (get @sub-handlers (first query))]
    (when-not f (throw (ex-info (str "no subscription for " (first query)) {:query query})))
    (f @app-db query)))
