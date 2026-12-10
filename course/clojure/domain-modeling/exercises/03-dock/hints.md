**Tools:** `update-in` and `assoc-in` change values deep inside nested maps. `conj` adds to a set. `->` threads the state
through several changes.

```clojure
(update-in {:a {:b #{1}}} [:a :b] conj 2)     ; => {:a {:b #{1 2}}}
```

## Steps

1. Start with `(-> state`.
2. Add the bike to the station: `(update-in [:stations station-id :bikes] conj bike-id)`.
3. Update the bike: `(assoc-in [:bikes bike-id :status] :docked)` and `(assoc-in [:bikes bike-id :station] station-id)`.
