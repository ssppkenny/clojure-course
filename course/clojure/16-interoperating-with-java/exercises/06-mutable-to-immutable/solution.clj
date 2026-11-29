(defn collect-items [items]
  (let [result (java.util.ArrayList.)]
    (doseq [item items]
      (.add result item))
    (vec result)))
