`*scale*` is a **dynamic var** with the value `1`. The function `scaled-by` below is meant to multiply every item of `xs` by `factor`, by using `*scale*`, which it sets with `binding` to `factor`. It does not work: the result is as if `*scale*` were still `1`. Find out why and fix it.

The body of `binding` runs, and **then the binding ends**. `map` returns a lazy sequence that has not run yet. It runs later, when the caller reads it, and by then `*scale*` is `1` again. Force the sequence **inside** the `binding`, with `mapv` (a vector, right away).

```clojure example
(vec (scaled-by 10 [1 2]))
; => [10 20]

(binding [*scale* 7] *scale*)
; => 7

*scale*
; => 1
```
