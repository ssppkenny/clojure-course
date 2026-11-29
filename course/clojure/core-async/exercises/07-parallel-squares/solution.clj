(defn square-later [x]
  (go (do (<! (timeout 300))
          (* x x))))

(defn parallel-squares [items]
  (let [out (chan 4)]
    (a/pipeline-async 4 out
      (fn [x result]
        (go (do (>! result (<! (square-later x)))
                (close! result))))
      (a/to-chan! items))
    (a/into [] out)))
