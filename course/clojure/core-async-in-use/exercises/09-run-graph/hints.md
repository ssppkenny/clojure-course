**Tools:** `clojure.lang.PersistentQueue/EMPTY`, `peek`, `pop`, `conj`, `into`, `for`, `update-vals`, `loop`/`recur`.

```clojure
(def q (conj clojure.lang.PersistentQueue/EMPTY [:a 1] [:b 2]))
(peek q)            ; => [:a 1]      the oldest
(peek (pop q))      ; => [:b 2]
(peek clojure.lang.PersistentQueue/EMPTY)   ; => nil    empty
(update-vals {:n {:init (fn [] 0)}} (fn [node] ((:init node))))
; => {:n 0}        the starting state of every node
```

## Steps

1. Start values: the queue (from `for` over the messages and the nodes of `(connections :in)`), the map of states (`update-vals` over `nodes`), and an empty vector for the output.
2. `loop`: look at `(peek queue)`. If there is nothing, the loop returns the output.
3. If the target is in `nodes`, call its `:step` on its own state, store the new state, and add the new `[name message]` pairs to the end of `(pop queue)`.
4. If it is not in `nodes`, add the message to the output.
