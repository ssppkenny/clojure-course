(defn wait-for [p ms]
  (deref p ms :gave-up))
