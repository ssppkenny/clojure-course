**Tools:** `into`, `mapcat`.

```clojure
(into [] (mapcat :items) [{:items [1 2]} {:items [3]}])   ; => [1 2 3]
```

## Steps

1. The step is `(mapcat :items)`.
2. `(into [] step orders)`.
