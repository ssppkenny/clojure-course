(defn filter-stage [pred in]
  (let [out (chan 10)]
    (go-loop []
      (if-some [v (<! in)]
        (do (when (pred v) (>! out v))
            (recur))
        (close! out)))
    out))
