**Tools:** `counted?`, `associative?`, `reversible?` and `sorted?` ask about each ability. `cond->` adds to a value only when
a test is true.

```clojure
(cond-> #{} true (conj :yes) false (conj :no))   ; => #{:yes}
```

## Steps

1. Start with `(cond-> #{}`.
2. Add one pair per ability, for example `(counted? coll) (conj :counted)`.
