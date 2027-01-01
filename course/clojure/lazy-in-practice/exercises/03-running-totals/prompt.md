Write `running-totals`. It takes `xs`, a **sequence of numbers**, and returns a **vector** with the **total so far** after each item: `[1 2 3 4]` gives `[1 3 6 10]`. An empty `xs` gives `[]`.

`reduce` gives only the last total. `reductions` gives every step. The trap: `(reductions + [])` is `(0)`, with one item, because `(+)` with no arguments is `0`. To avoid it, give `reductions` a **starting value** `0` explicitly, then drop that first `0` with `rest`.

```clojure example
(running-totals [1 2 3 4])
; => [1 3 6 10]

(running-totals [])
; => []

(reductions + [1 2 3])
; => (1 3 6)

(reductions + [])
; => (0)

(reductions + 0 [1 2 3])
; => (0 1 3 6)
```
