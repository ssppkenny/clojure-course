(defn changes [readings]
  (into [] (comp (remove nil?) (dedupe)) readings))
