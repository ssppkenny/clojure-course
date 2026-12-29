**Tools:** `keep` (compare `map`).

```clojure
(map {:a 1} [:a :b])       ; => (1 nil)
(keep {:a 1} [:a :b])      ; => (1)
(keep #(when (even? %) (* % 10)) [1 2 3 4])   ; => (20 40)    only the non-nil answers are kept
```

## Steps

1. The function that looks a code up is the map `names` itself.
2. `keep` calls it on every code and drops the `nil` answers: `(keep names codes)`.
