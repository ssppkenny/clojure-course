(defn split-by-type [in types]
  (let [p (a/pub in :type)]
    (into {} (for [t types]
               (let [c (chan 10)]
                 (a/sub p t c)
                 [t c])))))
