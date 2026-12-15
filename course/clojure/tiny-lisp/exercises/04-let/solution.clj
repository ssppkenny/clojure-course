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
        let   (let [[bindings body] more]
                (evaluate body
                          (reduce (fn [e [name value]] (assoc e name (evaluate value e)))
                                  env
                                  (partition 2 bindings))))
        (let [[f & args] (map #(evaluate % env) expr)]
          (apply f args))))
    :else expr))
