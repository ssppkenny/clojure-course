(defn without-orders [customers orders]
  (vec ((tc/anti-join customers orders :customer) :customer)))
