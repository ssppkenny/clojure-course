(defmacro with-closing [[name expr] & body]
  `(let [~name ~expr
         result# (do ~@body)]
     (.close ~name)
     result#))
