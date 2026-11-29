(defn check-division-identity []
  (tc/quick-check 200
    (prop/for-all [a gen/pos-int
                   b gen/s-pos-int]
      (= a (+ (* b (quot a b)) (rem a b))))))
