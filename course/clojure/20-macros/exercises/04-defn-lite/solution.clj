(defmacro defn-lite [fname params & forms]
  `(def ~fname (fn ~params ~@forms)))

(defn-lite plus2 [a b] (+ a b))
