(declare evaluate)

(defn lookup [sym]
  (deref (ns-resolve *ns* sym)))

(defn evaluate-items [items]
  nil) ; your code

(defn evaluate-call [form]
  nil) ; your code

(defn evaluate [form]
  (cond
    (or (number? form) (string? form) (keyword? form)) form
    (symbol? form) (lookup form)
    (vector? form) (vec (evaluate-items form))
    (list? form) (evaluate-call form)
    :else :cannot-evaluate))
