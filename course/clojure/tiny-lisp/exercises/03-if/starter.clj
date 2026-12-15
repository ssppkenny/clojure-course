(defn evaluate [expr env]
  (cond
    (symbol? expr) (if (contains? env expr)
                     (env expr)
                     (throw (ex-info (str "Unbound symbol: " expr) {})))
    (seq? expr) (let [[f & args] (map #(evaluate % env) expr)]
                  (apply f args)) ; ...but quote and if come first
    :else expr))
