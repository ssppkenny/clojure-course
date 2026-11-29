(defn take-or-late [ch ms]
  (go (let [[v port] (alts! [ch (timeout ms)])]
        (if (= port ch) v :late))))
