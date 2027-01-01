**Tools:** `into` with `#{}`, `comp`, `filter`, `map`, `first`, `some`.

```clojure
(some #{:c} [:a :b :c])            ; => :c        is :c in this vector?
(into #{} (map key) {:a 1 :b 2})   ; => #{:a :b}  the keys of a map
```

## Steps

1. A map is a collection of `[name targets]` pairs. Keep the pairs whose `targets` contain `node`.
2. Take the name (the `key`) of each pair that is left.
3. Put them in a set with `into #{}`.
