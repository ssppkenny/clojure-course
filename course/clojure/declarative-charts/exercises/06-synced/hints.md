**Tools:** `subvec`, `min`, `count`, destructuring `[from to]`, `dashboard`.

```clojure
(subvec [:a :b :c :d] 1 3)       ; => [:b :c]
(min 9 4)                        ; => 4
```

## Steps

1. `visible`: `(subvec data from (min to (count data)))`.
2. `synced-dashboard`: `(dashboard specs (visible data range))`.
