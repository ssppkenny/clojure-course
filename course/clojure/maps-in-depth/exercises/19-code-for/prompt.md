`clojure.set` is available as `set/`. Write `code-for`. It takes `codes`, a **map** from a short code (keyword) to a name (string), and `colour`, a **string**. It returns the **code** whose name is `colour`, or `nil` if no code has that name. A map is built to be asked about its keys, so to ask about a **value** you turn it around first: `set/map-invert` swaps keys and values.

Use it when the values are all different (if two keys have the same value, `map-invert` keeps only one of them).

```clojure example
(code-for {:r "red" :g "green" :b "blue"} "green")
; => :g

(code-for {:r "red"} "pink")
; => nil

(set/map-invert {:r "red" :g "green"})
; => {"red" :r, "green" :g}
```
