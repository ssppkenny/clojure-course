(defn centre [xs]
  {:mean (transduce identity k/mean xs)
   :median (transduce identity k/median xs)})
