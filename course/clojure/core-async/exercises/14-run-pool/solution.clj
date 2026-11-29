(defn run-pool [n f items]
  (let [jobs (a/to-chan! items)
        workers (mapv (fn [_]
                        (a/thread
                          (loop [acc []]
                            (if-some [x (a/<!! jobs)]
                              (recur (conj acc (f x)))
                              acc))))
                      (range n))]
    (go (into [] cat (<! (a/into [] (a/merge workers)))))))
