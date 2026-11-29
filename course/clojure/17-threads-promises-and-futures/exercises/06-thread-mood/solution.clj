(def ^:dynamic *mood* :calm)

(defn mood-in-thread [mood]
  (let [result (promise)]
    (.start (Thread. #(binding [*mood* mood]
                        (deliver result *mood*))))
    (deref result 2000 :timed-out)))
