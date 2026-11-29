(defrecord Plant [name light height])

(def mint (map->Plant
            {:plant-name "Mint"
             :sun "part-shade"
             :cm 25}))
