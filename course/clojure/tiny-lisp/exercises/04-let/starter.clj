(defn evaluate [expr env]
  (cond
    (symbol? expr) (if (contains? env expr)
                     (env expr)
                     (throw (ex-info (str "Unbound symbol: " expr) {})))
    (seq? expr)
    (let [[head & more] expr]
      (case head
        quote (first more)
        if    (let [[test then else] more]
                (if (evaluate test env)
                  (evaluate then env)
                  (evaluate else env)))
        ;; your clause for let here
        (let [[f & args] (map #(evaluate % env) expr)]
          (apply f args))))
    :else expr))
