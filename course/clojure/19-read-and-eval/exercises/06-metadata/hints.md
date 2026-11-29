**Tools:** `(with-meta value map)` returns the value with metadata attached, and `(meta value)` returns that map. Metadata is
**extra**: it does not take part in `=`.

```clojure
(def v (with-meta [1 2] {:tag :demo}))
(meta v)             ; => {:tag :demo}
(= v [1 2])          ; => true
```

## Steps

1. `readings-a` is `(def readings-a (with-meta [18 21 19] {:unit :celsius}))`.
2. `readings-b` is the same with `{:unit :fahrenheit}`.
