(defn run-chain-async [chain ctx]
  (let [fs (concat (keep :enter chain) (keep :leave (reverse chain)))]
    (go (loop [fs fs, ctx ctx]
          (if (empty? fs)
            ctx
            (let [r ((first fs) ctx)]
              (recur (rest fs) (if (chan? r) (<! r) r))))))))
