(defn zero-missing [ds]
  (tc/replace-missing ds :score :value 0))
