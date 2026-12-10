(defmacro with-closing [[name expr] & body]
  `(let [~name ~expr]
     (try
       ~@body
       (finally
         (.close ~name)))))
