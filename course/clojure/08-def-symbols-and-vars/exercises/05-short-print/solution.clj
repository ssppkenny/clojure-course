(defn short-print [coll]
  (binding [*print-length* 2]
    (pr-str coll)))
