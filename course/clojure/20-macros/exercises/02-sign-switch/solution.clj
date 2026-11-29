(defmacro sign-switch [n neg zero pos]
  `(cond
     (neg? ~n) ~neg
     (zero? ~n) ~zero
     :else ~pos))
