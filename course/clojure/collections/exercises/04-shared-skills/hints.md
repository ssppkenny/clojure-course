**Tools:** `set/intersection`, `set/difference` and `set/union` each take sets and return a set. Order matters only for
`difference`: it keeps what is in the first set and not in the others.

```clojure
(set/union #{1 2} #{2 3})        ; => #{1 2 3}
(set/difference #{1 2} #{2 3})   ; => #{1}
```

## Steps

1. `shared` is `(set/intersection a b)`.
2. `only-first` is `(set/difference a b)`.
3. `all-skills` is `(set/union a b)`.
