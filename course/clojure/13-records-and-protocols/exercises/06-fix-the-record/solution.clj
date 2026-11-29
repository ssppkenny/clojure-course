(defrecord Plant [name light height])

(def mint (map->Plant
            {:name "Mint"
             :light "part-shade"
             :height 25}))
