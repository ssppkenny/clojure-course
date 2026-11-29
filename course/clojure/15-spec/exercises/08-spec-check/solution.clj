(s/def :shop.item/name string?)
(s/def :shop.item/price pos-int?)
(s/def :shop/item
  (s/keys :req-un [:shop.item/name :shop.item/price]))

(defn item-label [item]
  (str (:name item) " costs " (:price item)))

(s/fdef item-label
  :args (s/cat :item :shop/item)
  :ret (s/and string? #(re-find #"costs" %))
  :fn (fn [{:keys [args ret]}]
        (let [price (str (-> args :item :price))]
          (not (neg? (.indexOf ret price))))))
