(defn related? [a b records]
  (> (abs (transduce identity (k/correlation a b) records)) 0.8))
