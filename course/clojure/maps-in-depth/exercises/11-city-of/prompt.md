Write `city-of`. It takes `user`, a **map** that may look like `{:name "Ann" :profile {:age 30 :address {:city "Oslo"}}}`: the city is inside `:address`, which is inside `:profile`. Return the city. When the path does not lead anywhere (no `:profile`, or no `:address`, or no `:city`), return the **string** `"unknown"`.

`get-in` follows a **path**, a vector of keys, in one call: `(get-in map [k1 k2 k3] default)`. The default is used only when a key is **missing**. A key that is present with the value `nil` gives `nil`.

```clojure example
(city-of {:name "Ann" :profile {:age 30 :address {:city "Oslo"}}})
; => "Oslo"

(city-of {:name "Bo"})
; => "unknown"

(city-of {:profile {:address {:city nil}}})
; => nil

(get-in {:a {:b 1}} [:a :b])
; => 1
```
