**Tools:** `and`, `contains?`, `empty?`, `update` with `conj`, `dec`.

```clojure
(update {:bullets []} :bullets conj {:x 1})      ; => {:bullets [{:x 1}]}
(dec 9)                                          ; => 8
```

## Steps

1. `(and (contains? pressed :fire) (empty? bullets))` is the condition.
2. If true: `(update world :bullets conj {:x (:x player) :y (dec (:y player)) :w 1 :h 1})`.
3. If not: `world`.
