(defrecord Plant [name light height])

(defprotocol Sized
  (size [x]))

(extend-protocol Sized
  Plant
  (size [p] (:height p))
  String
  (size [s] (count s))
  Long
  (size [n] n))
