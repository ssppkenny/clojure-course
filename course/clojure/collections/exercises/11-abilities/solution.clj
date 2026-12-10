(defn abilities [coll]
  (cond-> #{}
    (counted? coll)     (conj :counted)
    (associative? coll) (conj :associative)
    (reversible? coll)  (conj :reversible)
    (sorted? coll)      (conj :sorted)))
