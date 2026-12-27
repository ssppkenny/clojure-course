**Tools:** `->`, `update`, `for` with `:let` and `:when`, `mapv`, `vec`, `pos?`.

```clojure
(vec (for [x [1 2 3] :let [y (* x 10)] :when (> y 10)] y))      ; => [20 30]
(update {:y 8} :y - 3)                                          ; => {:y 5}
```

## Steps

1. `(-> world (update :bullets ...) (update :enemies ...))`.
2. Bullets: `(vec (for [b bs :let [b (update b :y - (* bullet-speed dt))] :when (pos? (+ (:y b) (:h b)))] b))`.
3. Enemies: `(mapv #(update % :y + (* enemy-speed dt)) es)`.
