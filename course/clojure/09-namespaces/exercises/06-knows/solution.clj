(ns units)

(def inches-per-foot 12)

(ns inspector)

(defn knows? [ns-sym sym]
  (contains? (ns-map ns-sym) sym))
