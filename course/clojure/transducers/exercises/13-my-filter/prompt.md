Write `my-filter`, a step that works like `(filter pred)`. The frame is the same as in `my-map`. Only the two-argument arity is different: when `(pred x)` is true, hand the item on with `(rf result x)`. When it is false, **do not call `rf`**: return `result` unchanged. That is how an item is dropped.

```clojure example
(into [] (my-filter even?) [1 2 3 4 5])
; => [2 4]

(transduce (my-filter even?) + [1 2 4 5])
; => 6

(into [] (comp (my-filter even?) (take 3)) (range))
; => [0 2 4]
```
