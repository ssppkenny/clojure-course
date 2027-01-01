(defn running-sum []
  (fn [rf]
    (let [total (volatile! 0)]
      (fn
        ([] (rf))
        ([result] (rf result))
        ([result x] (rf result (vswap! total + x)))))))
