Write `(run-graph nodes connections messages)`, a **pure** function that runs a data-flow graph.

- `nodes` is a map from a node's name to a node (`:init` and `:step`, as in the last exercise). `xf->node` and `distinct-node` are defined for you.
- `connections` is a map from a name to the **vector of names it sends its outgoing messages to**. `:in` is not a node: it lists the nodes that receive the `messages` you give. `:out` is not a node either: it is where the results are collected.
- The result is the vector of messages that arrived at `:out`, in order.

**The rule for the order** (so that everybody gets the same answer): keep a **queue** of `[target message]` pairs, first in, first out. At the start, for each message (in order) and for each node in `(connections :in)` (in order), add `[node message]`. Then take the oldest pair. If its target is a node, call its `:step` with that node's own state and the message, store the new state, and for each outgoing message (in order), and for each name in `(connections target)` (in order), add `[name outgoing]` at the **back** of the queue. If the target is not a node (it is `:out`), collect the message.

Every node starts with the state `((:init node))`, and keeps its own state between messages. Nothing here waits or uses a channel. Putting each node on a `go` block is a choice that you can make later.

```clojure example
(run-graph {:n (xf->node (map inc))}
           {:in [:n] :n [:out]}
           [1 2 3])
; => [2 3 4]
```
