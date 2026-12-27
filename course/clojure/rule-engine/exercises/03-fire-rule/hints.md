**Tools:** destructuring `{:keys [given where then]}`, `filter`, `mapcat`, `distinct`, `remove` with a set, `(or where (constantly true))`, `vec`, `match-patterns` (defined).

```clojure
(mapcat (fn [n] [n n]) [1 2])       ; => (1 1 2 2)
(remove #{1 2} [1 2 3 4])           ; => (3 4)
(filter (or nil (constantly true)) [1 2])   ; => (1 2)
```

## Steps

1. Find the bindings: `(match-patterns given facts {})`.
2. Keep only those that pass `where`. A rule may have no `:where`: then `where` is `nil`, and `(or where (constantly true))` is a test that always passes.
3. Call `then` on each of the bindings and join the vectors it returns: `mapcat`.
4. Take out the duplicates (`distinct`), and the facts that are already in `facts` (`(remove (set facts))`), and make a vector.
