(defn shared [a b]
  (set/intersection a b))

(defn only-first [a b]
  (set/difference a b))

(defn all-skills [a b]
  (set/union a b))
