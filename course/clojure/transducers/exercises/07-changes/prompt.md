Write `changes`. It takes `readings`, a **sequence of values** from a sensor (for example `:ok` and `:fail`, or numbers). Some readings are `nil`: the sensor did not answer. Return a **vector** with the `nil` readings removed and every run of equal readings shortened to one. Equal readings that are separated only by `nil` also count as one run.

Two steps, in this order: first `(remove nil?)`, then `(dedupe)`. (`dedupe` drops an item equal to the one just before it. `distinct` would be different: it drops every item seen before, anywhere.)

```clojure example
(changes [:ok :ok nil :fail :fail :ok])
; => [:ok :fail :ok]

(changes [1 1 2 2 2 1])
; => [1 2 1]

(into [] (distinct) [1 1 2 2 2 1])
; => [1 2]
```
