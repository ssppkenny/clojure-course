(defn settled [readings]
  (->> readings
       (drop-while #(< % 15))
       dedupe
       vec))
