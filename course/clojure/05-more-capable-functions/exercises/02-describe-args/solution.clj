(defn describe-args [x & more]
  {:first x :others (vec more)})
