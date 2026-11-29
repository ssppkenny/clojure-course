(defn warm? [temp]
  (>= temp 20))

(defn warm-days [temps]
  (filter warm? temps))

(defn any-warm? [temps]
  (some warm? temps))
