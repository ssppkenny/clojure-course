**Tools:** `keys`, `sort`, `vec`, `get`, `if-let`, `throw`, `ex-info`, `Math/abs`, `apply max`, destructuring `{:keys [name]}`.

```clojure
(vec (sort (keys {"b" 1 "a" 2})))                  ; => ["a" "b"]
(apply max (map #(Math/abs (double %)) [-3 2]))    ; => 3.0
```

## Steps

1. `:list-tracks (fn [_] (vec (sort (keys disk))))`.
2. `:load-track`: look the name up with `(get disk name)`; if it is `nil`, throw `(ex-info (str "no such file: " name) {})`.
3. `:info`: the same lookup, then `{:name name :length (count samples) :peak ...}`.
