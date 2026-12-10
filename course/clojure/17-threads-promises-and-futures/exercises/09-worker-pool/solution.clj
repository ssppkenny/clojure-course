(defn process-all [f jobs workers]
  (let [queue (java.util.concurrent.LinkedBlockingQueue.)
        pool (java.util.concurrent.Executors/newFixedThreadPool workers)
        results (atom {})]
    (doseq [job jobs]
      (.put queue job))
    (dotimes [_ workers]
      (.submit pool ^Runnable
               (fn []
                 (loop []
                   (when-let [job (.poll queue 50 java.util.concurrent.TimeUnit/MILLISECONDS)]
                     (swap! results assoc job (f job))
                     (recur))))))
    (.shutdown pool)
    (.awaitTermination pool 10 java.util.concurrent.TimeUnit/SECONDS)
    @results))
