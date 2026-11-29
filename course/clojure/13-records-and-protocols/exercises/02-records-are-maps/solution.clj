(defrecord Plant [name light height])

(def fern (->Plant "Fern" "shade" 40))

(def taller (assoc fern :height 55))
(def with-pot (assoc fern :pot "clay"))
