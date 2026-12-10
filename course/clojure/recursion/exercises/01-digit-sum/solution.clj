(defn digit-sum [n]
  (if (< n 10)
    n
    (+ (rem n 10) (digit-sum (quot n 10)))))
