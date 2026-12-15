(defn make-sum [a b]
  (cond
    (and (number? a) (number? b)) (+ a b)
    (= a 0) b
    (= b 0) a
    :else (list '+ a b)))
