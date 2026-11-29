**Tools:** `dissoc` takes a map and any number of keys, and returns a new map without them. Keys that aren't there are
quietly ignored.

```clojure
(dissoc {:a 1 :b 2 :c 3} :a :c)    ; => {:b 2}
(dissoc {:a 1} :zzz)               ; => {:a 1}
```

## Steps

1. Define `bare` with one parameter.
2. Call `dissoc` with the plant and the two keys, in a single call.
