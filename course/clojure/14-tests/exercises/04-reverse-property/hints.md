**Tools:** `(gen/vector gen/int)` generates vectors of integers. `(prop/for-all [v gen]
test-expression)` states the property. `(tc/quick-check n property)` runs it on `n`
random cases and returns a map with `:pass?` and `:num-tests`.

```clojure
(tc/quick-check 20
  (prop/for-all [n gen/int]
    (= n (- (- n)))))
```

## Steps

1. Define `check-reverse-twice` with no parameters.
2. Call `(tc/quick-check 100 ...)`.
3. Its property is `(prop/for-all [v (gen/vector gen/int)] (= v (reverse (reverse v))))`.
