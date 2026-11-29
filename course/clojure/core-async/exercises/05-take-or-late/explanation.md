What if the value never comes? A process that waits forever on a channel is **stuck**. A very common remedy is to wait for the value **or give up after a while**.

`(alts! [c1 c2 ...])` waits on several channels at once and returns **`[value channel]`** for the first one that is ready, so you know which one answered. And `(timeout ms)` makes a channel that **closes after `ms` milliseconds**. Combine the two and the timeout is simply one more channel to wait on:

```clojure
(a/<!! (go (let [t (timeout 50)
                 [v port] (alts! [(chan) t])]       ; nothing ever arrives on (chan)
             [v (= port t)])))
;; => [nil true]    after 50 ms the timeout channel closed first, so v is nil
```

The `port` in the result tells you who answered. Compare it with `=` against the channels you passed in to tell the cases apart. Like `<!`, `alts!` works **inside `go` blocks** (its blocking twin, outside them, is `a/alts!!`).

A `go` block returns a channel with the value of its last expression, so a function that wants to answer "the value, or `:late`" can simply return a `go` block that does the `alts!` and then chooses.

In this task you write exactly that: the value from `ch`, or `:late` after `ms` milliseconds.
