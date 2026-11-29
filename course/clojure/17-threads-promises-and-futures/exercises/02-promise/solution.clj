(defn compute-in-thread [f]
  (let [p (promise)]
    (.start (Thread. #(deliver p (f))))
    p))
