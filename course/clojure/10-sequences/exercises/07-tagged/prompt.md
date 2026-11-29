`tagged` should add a `:tag` of `:new` to an item map and still return a **map**. It doesn't work:
`(:tag (tagged {:name "lamp"}))` is `nil`. Run it, find out why, and fix it.
