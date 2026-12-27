**Tools:** `cond->` (adds a step only when the test is true), `clojure.string/blank?`, `number?`, `<=` with three arguments, `conj`.

```clojure
(cond-> [] true (conj "a") false (conj "b"))      ; => ["a"]
(clojure.string/blank? "  ")                      ; => true
(<= 0 50 100)                                     ; => true
```

## Steps

1. Start with `(cond-> [] ...)`: an empty vector.
2. First pair: `(clojure.string/blank? name)` and `(conj "Name is required")`.
3. Second pair: `(not (and (number? points) (<= 0 points 100)))` and `(conj "Points must be 0 to 100")`.
