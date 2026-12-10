(def empty-line clojure.lang.PersistentQueue/EMPTY)

(defn join [line customer]
  (conj line customer))

(defn serve [line]
  (if (empty? line)
    [nil line]
    [(peek line) (pop line)]))
