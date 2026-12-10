(defprotocol Amount
  (amount-text [this]))

(defrecord Coin [cents]
  Amount
  (amount-text [this]
    (format "%d.%02d" (quot cents 100) (rem cents 100))))
