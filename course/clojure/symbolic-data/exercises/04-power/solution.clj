(defn deriv [expr var]
  (cond
    (number? expr) 0
    (symbol? expr) (if (= expr var) 1 0)
    :else (let [[op a b] expr]
            (case op
              + (make-sum (deriv a var) (deriv b var))
              * (make-sum (make-product a (deriv b var))
                          (make-product (deriv a var) b))
              ** (make-product (make-product b (make-exp a (dec b)))
                               (deriv a var))))))
