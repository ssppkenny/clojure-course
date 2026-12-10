(defn timeline [events]
  (into (sorted-map) (map (juxt :year :what) events)))

(defn since [tl year]
  (mapv val (subseq tl >= year)))
