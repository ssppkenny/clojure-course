(defmacro kind-of [x]
  `(let [v# ~x]
     (cond
       (map? v#) :a-map
       (set? v#) :a-set
       (string? v#) :a-string
       :else :no-idea)))
