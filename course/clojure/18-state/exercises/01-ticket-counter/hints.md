**Tools:** `(atom 0)` makes the atom, `@tickets` (or `deref`) reads it, and `(swap! tickets f)` sets it to
`(f old-value)` safely, and returns the new value.

```clojure
(def visits (atom 0))
(swap! visits inc)       ; => 1
(swap! visits + 12)      ; => 13
```

## Steps

1. `tickets` is `(def tickets (atom 0))`.
2. `sell!` takes no parameters.
3. Its body is `(swap! tickets inc)`, whose value is the new count.
