(defrecord Plant [name light height])

(def fern (->Plant "Fern" "shade" 40))

(def cactus (map->Plant {:name "Cactus" :light "sun" :height 12}))
