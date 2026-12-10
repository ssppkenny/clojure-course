(defn run-all [jobs]
  (mapv (fn [job] (job)) jobs))
