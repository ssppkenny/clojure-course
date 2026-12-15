(defn count-change [amount coins]
  (cond
    (zero? amount) 1
    (or (neg? amount) (empty? coins)) 0
    :else (+ (count-change amount (rest coins))
             (count-change (- amount (first coins)) coins))))
