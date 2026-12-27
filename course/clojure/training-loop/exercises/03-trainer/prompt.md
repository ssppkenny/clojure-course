`train-epoch`, `accuracy` and `new-trainer` are defined. A **trainer** is a map that holds everything about a training run. `(new-trainer data lr)` makes a new one:

```clojure
(new-trainer AND 1)
; a map with: :model {:w [0 0] :b 0}, :data AND, :lr 1, :epoch 0, :running? false, :history []
```

(`:history` is a vector with the accuracy after each epoch.) Write `trainer-update`. It takes a trainer and an **event** (a vector) and returns the new trainer:

- `[:start]`: `:running?` becomes `true`. `[:stop]`: `:running?` becomes `false`.
- `[:reset]`: returns a new trainer (from `new-trainer`) with the same `:data` and `:lr`.
- `[:tick]`: if the trainer is **not running**, nothing changes. If it **is running**: the new `:model` is `(train-epoch model data lr)`, `:epoch` grows by 1, the accuracy of the **new** model is added at the end of `:history`, and `:running?` stays `true` only if that accuracy is **below 1.0** (a trainer that has learned everything stops itself).
- any other event: nothing changes.

```clojure example
(select-keys (trainer-update (new-trainer AND 1) [:start]) [:epoch :running?])
; => {:epoch 0, :running? true}

(let [t (new-trainer AND 1)]
  (= t (trainer-update t [:tick])))
; => true

(let [t (reduce trainer-update (new-trainer AND 1) (cons [:start] (repeat 5 [:tick])))]
  (select-keys t [:model :epoch :history :running?]))
; => {:model {:w [2 1], :b -3},
;     :epoch 5,
;     :history [0.25 0.5 0.75 0.5 1.0],
;     :running? false}

(let [t (reduce trainer-update (new-trainer AND 1) [[:start] [:tick] [:reset]])]
  (select-keys t [:epoch :history :running?]))
; => {:epoch 0, :history [], :running? false}
```
