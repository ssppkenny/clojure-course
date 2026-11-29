(defn shout-city [person]
  (if-let [city (:city person)]
    (.toUpperCase city)
    "NOWHERE"))
