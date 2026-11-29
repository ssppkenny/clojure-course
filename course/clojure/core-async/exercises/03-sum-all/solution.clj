(defn sum-all [c]
  (go-loop [total 0]
    (if-some [v (<! c)]
      (recur (+ total v))
      total)))
