Register these specs with `s/def`: `:shop.item/name` is a string, `:shop.item/price` is a positive integer (`pos-int?`),
and `:shop/item` is a map that requires the unqualified keys `:name` and `:price` (use `s/keys` with `:req-un`).
