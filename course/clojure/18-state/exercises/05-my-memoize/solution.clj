(defn my-memoize [f]
  (let [cache (atom {})]
    (fn [& args]
      (if-let [entry (find @cache args)]
        (val entry)
        (let [result (apply f args)]
          (swap! cache assoc args result)
          result)))))
