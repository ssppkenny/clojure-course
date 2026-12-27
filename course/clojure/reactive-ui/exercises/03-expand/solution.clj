(defn expand [x]
  (cond
    (and (vector? x) (fn? (first x))) (expand (apply (first x) (rest x)))
    (vector? x)
    (let [[tag & more] x
          attrs (when (map? (first more)) [(first more)])
          children (if attrs (rest more) more)]
      (into (into [tag] attrs)
            (mapcat (fn [c] (if (seq? c) (map expand c) [(expand c)])))
            children))
    :else x))
