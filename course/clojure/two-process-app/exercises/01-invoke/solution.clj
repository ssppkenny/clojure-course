(defn invoke [cmd args]
  (if-let [f (get commands cmd)]
    (try {:ok (f args)} (catch Exception e {:error (ex-message e)}))
    {:error (str "unknown command: " cmd)}))
