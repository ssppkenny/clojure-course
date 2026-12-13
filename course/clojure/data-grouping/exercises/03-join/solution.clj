(defn orders-with-city [orders customers]
  (tc/inner-join orders customers :customer))
