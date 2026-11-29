**Tools:** `conj` returns a new collection and never changes the old one. If you don't keep the new collection, it
is thrown away. `def` gives a value a name.

```clojure
(def short-list [1 2])
(conj short-list 3)                   ; builds [1 2 3], then forgets it
(def longer-list (conj short-list 3)) ; keeps it
```

## Steps

1. The line `(conj fruits "fig")` builds a new vector, and then nothing uses it.
2. Give the result a name with `def`: `more-fruits`.
3. Don't touch `fruits`.
