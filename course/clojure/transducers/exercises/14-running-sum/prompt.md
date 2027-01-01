Write `running-sum`. It takes **no arguments** and returns a step: for every item it lets through the **sum of all the items so far**, including this one. `[1 2 3 4]` becomes `[1 3 6 10]`.

A step with a memory keeps it in a `volatile!`. It must be created **inside** `(fn [rf] ...)`, with `let`, so that each run starts from a fresh `0`: `(let [total (volatile! 0)] ...)`. Then in the two-argument arity, `(vswap! total + x)` adds `x` to the total **and returns the new total**, which you hand on with `(rf result that-total)`.

```clojure example
(into [] (running-sum) [1 2 3 4])
; => [1 3 6 10]

(into [] (comp (running-sum) (filter even?)) [1 2 3 4 5])
; => [6 10]

(let [v (volatile! 10)] (vswap! v + 5))
; => 15
```
