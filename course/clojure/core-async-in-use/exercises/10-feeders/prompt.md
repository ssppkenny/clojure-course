Because the connections of the graph are **plain data**, the program can answer questions about itself. Write `(feeders connections node)`. It returns the **set** of names that send messages **to** `node`, that is, the names whose vector in `connections` contains it.

With a graph written as a map you can also draw it, list what depends on what, or check that every node is reachable, and these are all the same kind of small function.

```clojure example
(feeders {:in [:a] :a [:b :c] :b [:c] :c [:out]} :c)
; => #{:a :b}

(feeders {:in [:a] :a [:out]} :a)
; => #{:in}
```
