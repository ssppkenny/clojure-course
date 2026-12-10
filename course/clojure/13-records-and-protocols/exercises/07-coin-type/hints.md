**Tools:** `deftype` has the same shape as `defrecord`: a name, a field vector, then protocols and their methods. It also
creates the `->Coin` constructor. Its instances are not maps.

```clojure
(deftype Box [content])
(.-content (->Box 1))    ; => 1
(map? (->Box 1))         ; => false
```

## Steps

1. Change `defrecord` to `deftype`. Nothing else in the definition needs to change.
