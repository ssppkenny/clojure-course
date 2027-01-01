Write `first-over`. It takes `n` (a number) and `xs`, a **sequence of numbers** that may be **endless**. It returns the **first item that is greater than `n`**, or `nil` if there is none.

Do not make a whole new collection first. `filter` is lazy, and `first` reads only as far as it needs to. Together they stop at the first match, even on an endless `xs`.

```clojure example
(first-over 10 [3 12 7 40])
; => 12

(first-over 100 [1 2 3])
; => nil

(first-over 1000 (iterate #(* 2 %) 1))
; => 1024

(take 4 (iterate #(* 2 %) 1))
; => (1 2 4 8)
```
