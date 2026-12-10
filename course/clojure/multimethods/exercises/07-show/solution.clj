(defmulti show class)
(defmethod show String [s] (str "\"" s "\""))
(defmethod show :default [_] "?")

(defmethod show Number [n] (str "#" n))
(defmethod show clojure.lang.IPersistentVector [v] (str "[" (count v) " items]"))
