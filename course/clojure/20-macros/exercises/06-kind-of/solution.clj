(defn kind-of [x]
  (cond
    (map? x) :a-map
    (set? x) :a-set
    (string? x) :a-string
    :else :no-idea))
