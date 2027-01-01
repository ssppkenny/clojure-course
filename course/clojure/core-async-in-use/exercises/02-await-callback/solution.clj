(defn await-callback [f ms]
  (let [p (promise)]
    (f #(deliver p %))
    (deref p ms :timed-out)))
