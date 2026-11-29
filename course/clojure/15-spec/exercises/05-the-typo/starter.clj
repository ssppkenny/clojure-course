(s/def :shop.item/name string?)
(s/def :shop.item/pricee pos-int?)

(s/def :shop/item
  (s/keys :req-un [:shop.item/name :shop.item/price]))
