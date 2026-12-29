(defn code-for [codes colour]
  (get (set/map-invert codes) colour))
