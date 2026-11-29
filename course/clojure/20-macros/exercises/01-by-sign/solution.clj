(defmacro by-sign [n neg zero pos]
  (list 'cond (list 'neg? n) neg
              (list 'zero? n) zero
              :else pos))
