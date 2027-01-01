In a data-flow graph, a **node** is a map with two functions:

- `:init` takes nothing and returns the node's starting **state**,
- `:step` takes the state and one incoming **message**, and returns a vector `[new-state outgoing-messages]`.

You do not have to write `filter`, `map` and `distinct` again for the nodes: they already exist as transducers. Write `(xf->node xf)` that turns a transducer into a node. These nodes have **no state** (`:init` returns `nil`, and `:step` hands the state back as it got it). To find the outgoing messages, run the transducer on a collection that holds just the one message.

(A transducer that **remembers** things, like `distinct`, would forget them on every message with this trick, because each call starts a new run. Such nodes keep their memory in the node's state, and are written by hand, like `distinct-node` in the lesson.)

```clojure example
((:step (xf->node (filter even?))) nil 4)
; => [nil [4]]

((:step (xf->node (map inc))) nil 4)
; => [nil [5]]
```
