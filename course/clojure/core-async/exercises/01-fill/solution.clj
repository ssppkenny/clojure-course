(defn fill [c items]
  (vec (remove #(offer! c %) items)))
