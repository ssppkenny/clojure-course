(defn match-pattern [pattern fact bindings]
  (reduce-kv
   (fn [b k v]
     (let [fv (get fact k ::missing)]
       (cond
         (= fv ::missing) (reduced nil)
         (variable? v) (cond (not (contains? b v)) (assoc b v fv)
                             (= (b v) fv) b
                             :else (reduced nil))
         (= v fv) b
         :else (reduced nil))))
   bindings pattern))
