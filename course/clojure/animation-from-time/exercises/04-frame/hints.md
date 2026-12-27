**Tools:** `get` with a default, `mapv`.

```clojure
(get {:a 1} :b 99)                     ; => 99
((get {:a inc} :a dec) 5)              ; => 6
```

## Steps

1. `(get scale-fns mode (:static scale-fns))` is the function, or the static one if the mode is unknown.
2. Call it: `(f t tile mouse)`.
3. `frame` is `(mapv #(tile-scale mode t % mouse) tiles)`.
