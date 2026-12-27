**Tools:** `update`, `assoc`, destructuring `{:keys [ball]}`, `+`.

```clojure
(update {:x 5} :x + 2)               ; => {:x 7}
(assoc {:a 1 :ball {:x 1}} :ball {:x 9})      ; => {:a 1, :ball {:x 9}}
```

## Steps

1. Take `ball` out of the state.
2. The new ball is `(-> ball (update :x + (:dx ball)) (update :y + (:dy ball)))`.
3. Put it back with `(assoc state :ball new-ball)`.
