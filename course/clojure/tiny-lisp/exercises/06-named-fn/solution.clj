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
        fn    (let [[a b c] more]
                (if (symbol? a)
                  {:name a :params b :body c :env env}
                  {:params a :body b :env env}))
        (apply-fn (evaluate head env) (map #(evaluate % env) more))))
    :else expr))

(defn apply-fn [f args]
  (if (map? f)
    (evaluate (:body f)
              (merge (:env f)
                     (when (:name f) {(:name f) f})
                     (zipmap (:params f) args)))
    (apply f args)))
