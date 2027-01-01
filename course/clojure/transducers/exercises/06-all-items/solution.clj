(defn all-items [orders]
  (into [] (mapcat :items) orders))
