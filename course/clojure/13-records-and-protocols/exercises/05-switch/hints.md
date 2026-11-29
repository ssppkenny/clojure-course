**Tools:** `(reify Proto (method [this] ...))` creates a one-off object implementing a protocol, with no record type
needed. It may implement only some of the methods: calling a missing one throws an error.

```clojure
(defprotocol Namer (nm [this]))
(def anon (reify Namer (nm [this] "anonymous")))
(nm anon)       ; => "anonymous"
```

## Steps

1. `lamp` is `def` of `(reify Switch ...)` with both methods.
2. Each method takes `[this]` and returns the keyword.
3. `jammed` is another `reify` with only the `turn-on` method.
