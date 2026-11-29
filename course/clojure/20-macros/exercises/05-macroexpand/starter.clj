(defmacro unless [test & body]
  `(when (not ~test)
     ~@body))

(def expanded nil) ; your code
