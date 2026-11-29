(defn doubler [in out]
  (go (>! out (* 2 (<! in)))))
