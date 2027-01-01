(defn first-primes [n]
  (vec (take n (filter prime? (iterate inc 2)))))
