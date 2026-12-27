**Tools:** `->`, `if`.

```clojure
(-> 5 inc (* 2))                  ; => 12
(if false :a :b)                  ; => :b
```

## Steps

1. `(if (:running? state) ... state)`.
2. In the first branch: `(-> state move-ball bounce-walls bounce-paddle check-miss)`.
