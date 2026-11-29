(defn run-in-thread [f]
  (let [t (Thread. f)]
    (.start t)
    t))
