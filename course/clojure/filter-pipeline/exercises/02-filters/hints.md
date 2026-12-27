**Tools:** a map of `fn`s that return `fn`s, destructuring `{:keys [level]}`, `mapv`, `max`, `min`, `>=`.

```clojure
(def f ((fn [{:keys [n]}] (fn [x] (+ x n))) {:n 10}))
(f 5)                                  ; => 15
(max 0 (min 255 300))                  ; => 255
```

## Steps

1. `:invert (fn [_] (fn [px] (mapv #(- 255 %) px)))`.
2. `:grayscale`: `(fn [px] (let [g (luma px)] [g g g]))`.
3. `:threshold`: `(fn [{:keys [level]}] (fn [px] (if (>= (luma px) level) [255 255 255] [0 0 0])))`.
4. `:brightness`: `(fn [{:keys [amount]}] (fn [px] (mapv #(max 0 (min 255 (+ % amount))) px)))`.
