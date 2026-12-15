(defn evaluate [expr env]
  (cond
    (number? expr) expr
    (symbol? expr) (env expr)
    :else (let [[op a b] expr]
            ((operations op) (evaluate a env) (evaluate b env)))))
