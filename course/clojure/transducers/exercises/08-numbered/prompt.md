Write `numbered`. It takes `xs` (a sequence) and returns a **map** from the **position counted from 1** to the item: `["a" "b"]` becomes `{1 "a", 2 "b"}`.

`(map-indexed f)` is a step. It calls `(f index item)` where `index` counts from **0**, and your function must return a `[key value]` **pair**. Pour the pairs into `{}` with `into`: a map takes pairs.

```clojure example
(numbered ["a" "b" "c"])
; => {1 "a", 2 "b", 3 "c"}

(numbered [])
; => {}

(into [] (map-indexed vector) [:a :b])
; => [[0 :a] [1 :b]]
```
