(defn all-rows
  ([fetch] (all-rows fetch 0))
  ([fetch page]
   (lazy-seq
     (let [rows (fetch page)]
       (when (seq rows)
         (concat rows (all-rows fetch (inc page))))))))
