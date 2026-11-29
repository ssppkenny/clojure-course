(defn needs-escort? [adult? age height-cm]
  (and (not adult?)
       (or (< age 8) (< height-cm 110))))
