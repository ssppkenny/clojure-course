**Tools:** `case` with destructuring `[kind]`, `assoc`, `update` with `inc` and `conj`, `->`, `let`, `if`.

```clojure
(case :a :a 1 :b 2 0)          ; => 1
(-> {:n 0 :xs []} (update :n inc) (update :xs conj 5))       ; => {:n 1, :xs [5]}
```

## Steps

1. `(case kind :start ... :stop ... :reset ... :tick ... state)`; the last expression is the default.
2. `:reset`: `(new-trainer (:data state) (:lr state))`.
3. `:tick`: `(if (:running? state) (let [m ... a ...] (-> state (assoc :model m :running? (< a 1.0)) (update :epoch inc) (update :history conj a))) state)`.
