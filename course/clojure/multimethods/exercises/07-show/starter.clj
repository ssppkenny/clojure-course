(defmulti show class)
(defmethod show String [s] (str "\"" s "\""))
(defmethod show :default [_] "?")

;; your code: two more methods
