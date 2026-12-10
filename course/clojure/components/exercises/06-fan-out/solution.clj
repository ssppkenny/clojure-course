(defn fan-out [events n]
  (let [m (a/mult events)
        outs (vec (repeatedly n #(a/chan 10)))]
    (doseq [out outs]
      (a/tap m out))
    outs))
