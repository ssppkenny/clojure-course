(defn next-job [high low]
  (go (let [[v port] (alts! [high low] :priority true :default :none)]
        (cond (= port high) [:high v]
              (= port low)  [:low v]
              :else         :none))))
