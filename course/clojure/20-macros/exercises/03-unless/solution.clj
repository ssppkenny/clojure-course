(defmacro unless [test & body]
  `(when (not ~test)
     ~@body))
