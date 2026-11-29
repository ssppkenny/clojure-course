(defmacro unless [test & body]
  `(when (not ~test)
     ~@body))

(def expanded (macroexpand-1 '(unless (> 1 2) :ok)))
