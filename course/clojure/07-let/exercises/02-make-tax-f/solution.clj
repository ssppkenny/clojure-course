(defn make-tax-f [region tax-rates]
  (let [rate (tax-rates region)]
    (fn [price]
      (* price (+ 1 rate)))))
