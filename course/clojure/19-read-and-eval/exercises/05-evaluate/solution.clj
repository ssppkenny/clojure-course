(declare evaluate)

(defn lookup [sym]
  (deref (ns-resolve *ns* sym)))

(defn evaluate-items [items]
  (map evaluate items))

(defn evaluate-call [form]
  (let [[f & args] (evaluate-items form)]
    (apply f args)))

(defn evaluate [form]
  (cond
    (or (number? form) (string? form) (keyword? form)) form
    (symbol? form) (lookup form)
    (vector? form) (vec (evaluate-items form))
    (list? form) (evaluate-call form)
    :else :cannot-evaluate))
