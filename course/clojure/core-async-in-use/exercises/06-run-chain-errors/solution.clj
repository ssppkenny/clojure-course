(defn run-chain [chain ctx]
  (let [[ctx entered]
        (loop [ctx ctx, todo chain, entered []]
          (if (empty? todo)
            [ctx entered]
            (let [i (first todo)
                  entered (conj entered i)]
              (if-let [f (:enter i)]
                (let [r (try {:ctx (f ctx)}
                             (catch Throwable t {:error (ex-message t)}))]
                  (if (contains? r :error)
                    [(assoc ctx :error (:error r)) entered]
                    (recur (:ctx r) (rest todo) entered)))
                (recur ctx (rest todo) entered)))))]
    (reduce (fn [c i]
              (if-let [f (if (contains? c :error) (:error i) (:leave i))]
                (f c)
                c))
            ctx
            (reverse entered))))
