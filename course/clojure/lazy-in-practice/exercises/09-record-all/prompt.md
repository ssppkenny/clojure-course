`seen` is an atom that holds a vector, and `(record! x)` adds `x` to it and returns `x`. The function `record-all` below is supposed to call `record!` on **every** item of `xs`, **right away**, and return the results. It does not work: after a call, `seen` is still empty. Find out why and fix it.

`map` makes a **lazy** sequence, and nobody reads it, so `record!` never runs. Use the function that makes a **vector right away**: `mapv` takes the same arguments as `map`.

```clojure example
(do (reset! seen []) (record-all [1 2 3]) @seen)
; => [1 2 3]

(record-all [:a :b])
; => [:a :b]

(do (reset! seen []) (doall (map record! [7 8])) @seen)
; => [7 8]
```
