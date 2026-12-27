**Tools:** `update` (twice), `->`, `mapv`, `inc`.

```clojure
(-> {:n 1 :xs [1 2]} (update :n inc) (update :xs #(mapv inc %)))      ; => {:n 2, :xs [2 3]}
```

## Steps

1. `(-> state (update :frame inc) (update :shapes ...))`.
2. The function for `:shapes` maps `update-shape` over the vector: `#(mapv update-shape %)`.
