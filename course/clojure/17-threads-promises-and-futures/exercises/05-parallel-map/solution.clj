(defn parallel-map [f coll]
  (let [jobs (doall (map (fn [x] (future (f x))) coll))]
    (map deref jobs)))
