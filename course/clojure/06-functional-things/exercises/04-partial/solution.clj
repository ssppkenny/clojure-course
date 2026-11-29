(defn shorter-than [limit text]
  (< (count text) limit))

(def add-ten (partial + 10))
(def short? (partial shorter-than 5))
