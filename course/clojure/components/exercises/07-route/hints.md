**Tools:** `(a/pub ch topic-fn)` sorts the messages of `ch` by `(topic-fn message)`. `(a/sub p topic out)` sends the messages
with that topic to `out`. A pub drops messages whose topic has no subscriber.

```clojure
(def p (a/pub bus :type))
(a/sub p :paid paid-channel)
```

## Steps

1. Make the pub: `(let [p (a/pub bus :type)] ...)`.
2. For each `[topic out]` in the map, `(a/sub p topic out)`. `doseq` with destructuring does it.
