Write `all-items`. It takes `orders`, a **vector of maps**, each like `{:id 1 :items [:tea :jam]}` where `:items` is a **vector of keywords**. It returns **one flat vector** of all the items of all the orders, in order. Repeats stay.

`(mapcat f)` is the step for "each item gives a collection, and all those collections are joined". Here `f` is `:items`.

```clojure example
(all-items [{:id 1 :items [:tea :jam]} {:id 2 :items [:tea]} {:id 3 :items [:bread :tea]}])
; => [:tea :jam :tea :bread :tea]

(all-items [])
; => []

(into [] cat [[1 2] [3]])
; => [1 2 3]
```
