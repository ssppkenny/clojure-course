(defmacro when-it [test & body]
  `(let [~'it ~test]
     (when ~'it ~@body)))
