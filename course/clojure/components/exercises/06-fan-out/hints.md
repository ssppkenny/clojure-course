**Tools:** `(a/mult ch)` makes a mult of a channel. `(a/tap m out)` connects a new channel to it, and closes `out` when the
source closes. Give each output channel a buffer, such as `(a/chan 10)`, so that a slow reader doesn't hold up the others.

```clojure
(def m (a/mult source))
(a/tap m (a/chan 10))
```

## Steps

1. Make the mult: `(let [m (a/mult events)] ...)`.
2. Build the vector with `(vec (repeatedly n #(a/chan 10)))`.
3. `tap` each one with `doseq`, then return the vector.
