(defn mixer [inputs muted]
  (let [out (chan 10)
        m (a/mix out)]
    (doseq [c inputs] (a/admix m c))
    (a/toggle m (into {} (map (fn [c] [c {:mute true}])) muted))
    out))
