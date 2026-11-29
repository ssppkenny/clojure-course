**Tools:** `assoc` takes a map and one or more key/value pairs and returns a new map. It adds new keys and replaces
the values of existing ones.

```clojure
(assoc {:a 1} :b 2 :a 10)   ; => {:a 10, :b 2}
```

## Steps

1. Define `repot` with three parameters: `plant`, `height`, `pot`.
2. Call `assoc` on `plant` with two pairs: `:height` and the new height, `:pot` and the pot.
3. Return that result. You don't need to do anything to protect the original: maps are immutable.
