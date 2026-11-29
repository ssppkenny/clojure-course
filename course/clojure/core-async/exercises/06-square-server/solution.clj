(defn square-server [requests]
  (go (let [{:keys [n reply]} (<! requests)]
        (>! reply (* n n)))))
