(defn known-light? [light]
  (contains? #{"sun" "shade" "part-shade"} light))
