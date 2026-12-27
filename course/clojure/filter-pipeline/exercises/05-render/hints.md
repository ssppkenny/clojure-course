**Tools:** `nth` on a string, `quot`, `apply str`, `get` with a default.

```clojure
(nth " .:" 2)                       ; => \:
(quot 1280 256)                     ; => 5
((get {:a inc} :zzz dec) 10)        ; => 9
```

## Steps

1. `render-ascii`: for each row `(apply str (map (fn [px] (nth ramp (quot (* (first px) 10) 256))) row))`.
2. `renderers` is a map of the two functions.
3. `render`: `((get renderers renderer render-ascii) frame)`.
