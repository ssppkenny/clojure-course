Write `my-map`, a step that works like `(map f)`. It is a **function of `f`** that returns a **function of `rf`** (the reducing function of the next step), and that returns a **function with three arities**:

- no arguments: return `(rf)`,
- one argument, `result`: return `(rf result)` (the run is over),
- two arguments, `result` and `x`: hand the changed item on, with `(rf result (f x))`.

So there are three nested levels: `(defn my-map [f] (fn [rf] (fn ([] ...) ([result] ...) ([result x] ...))))`. Only the last arity does any work.

```clojure example
(into [] (my-map inc) [1 2 3])
; => [2 3 4]

(into [] (comp (my-map inc) (my-map #(* 2 %))) [1 2])
; => [4 6]

(transduce (my-map inc) + [1 2 3])
; => 9
```
