**Tools:** `(a/pub in :type)` makes the publication, `(a/sub p topic ch)`
subscribes. `into {}` builds a map from pairs, and `for` makes one pair per type.

```clojure
;; a similar function: a map from each name to a fresh atom
(defn atoms-for [names]
  (into {} (for [n names]
             [n (atom 0)])))
```

## Steps

1. Make the publication once, with `:type` as the topic function.
2. For each type, make a channel with `(chan 10)`.
3. Subscribe that channel to the publication for that type.
4. Return the pair `[type channel]` from the `for`, and wrap everything in `(into {} ...)`.
