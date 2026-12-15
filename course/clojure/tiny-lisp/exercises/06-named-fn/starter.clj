(declare apply-fn)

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
        fn    (let [[params body] more]
                {:params params :body body :env env})
        (apply-fn (evaluate head env) (map #(evaluate % env) more))))
    :else expr))

;; a closure is a map {:params [...] :body expr :env env}; a primitive is an ordinary function
(defn apply-fn [f args]
  (if (map? f)
    (evaluate (:body f) (merge (:env f) (zipmap (:params f) args)))
    (apply f args)))
