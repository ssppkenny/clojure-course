**Tools:** `&` in the parameter list collects the extra arguments. They arrive
as a sequence, or `nil` when there are none. `vec` turns that into a vector (and
`(vec nil)` is `[]`).

```clojure
(defn head-and-count [x & more]
  [x (count more)])
(head-and-count :a :b :c)   ; => [:a 2]
```

## Steps

1. The parameters are `[x & more]`: remember the spaces around the `&`.
2. Return a map with two keys.
3. `:first` is `x`, and `:others` is `(vec more)`.
