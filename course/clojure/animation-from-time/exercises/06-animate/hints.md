**Tools:** `mapv`, `frame`, `render-frame`.

```clojure
(mapv #(* % %) [1 2 3])        ; => [1 4 9]
```

## Steps

1. For one time `t`: `(render-frame (frame mode t tiles mouse) cols)`.
2. Do that for every time with `mapv`.
