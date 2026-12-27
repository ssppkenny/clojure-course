(defn summary [{:keys [epoch history running?]}]
  (let [acc (peek history)]
    {:epochs epoch
     :accuracy acc
     :status (cond running? :training
                   (= acc 1.0) :converged
                   :else :stopped)}))
