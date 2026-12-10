**Tools:** `cond->` threads a value through the steps whose test is true, like `->`, and skips the others. The tests are
evaluated against whatever names you use, not against the value being threaded.

```clojure
(cond-> {:n 1}
  true  (assoc :a 1)
  false (assoc :b 2))      ; => {:n 1, :a 1}
```

## Steps

1. Start with `(cond-> order`.
2. The first pair is `(>= (:total order) 100) (assoc :free-shipping true)`.
3. Then `(:express order) (update :total + 15)` and `(:note order) (assoc :needs-review true)`.
