**Tools:** `conj` adds an item and returns a new collection. For a vector it
adds at the end.

```clojure
(def v [1 2])
(conj v 3)    ; => [1 2 3]
v             ; => [1 2]   (unchanged)
```

## Steps

1. Define `with-new-last` with two parameters, the vector and the item.
2. Return `(conj ...)` of the two. Nothing else is needed: the original is never changed.
