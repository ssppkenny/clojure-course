(defn broadcast [in n]
  (let [m (a/mult in)]
    (vec (repeatedly n (fn []
                         (let [c (chan 10)]
                           (a/tap m c)
                           c))))))
