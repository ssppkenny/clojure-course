(defn make-product [a b]
  (cond
    (and (number? a) (number? b)) (* a b)
    (or (= a 0) (= b 0)) 0
    (= a 1) b
    (= b 1) a
    :else (list '* a b)))
