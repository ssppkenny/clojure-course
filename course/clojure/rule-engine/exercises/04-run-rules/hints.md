**Tools:** `loop` and `recur`, `set`, `into`, `mapcat`, `empty?`, `fire-rule` (defined).

```clojure
(into #{} (mapcat (fn [n] [n n])) [1 2])     ; => #{1 2}
(into #{1} #{2 3})                            ; => #{1 3 2}
```

## Steps

1. Keep the facts in a **set** (`(set facts)`) in the `loop`: it is the state that grows.
2. In one round, call `fire-rule` for every rule with the current facts and put all the new facts together in one set.
3. If there are no new facts, return the facts. Otherwise `recur` with the facts plus the new facts.
