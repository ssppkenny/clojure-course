**Tools:** `select-keys`, `dissoc`, `apply`.

```clojure
(select-keys {:a 1 :b 2 :c 3} [:a :c])   ; => {:a 1, :c 3}    keys in a vector
(apply dissoc {:a 1 :b 2 :c 3} [:a :c])  ; => {:b 2}          keys unpacked by apply
[1 (+ 1 1)]                              ; => [1 2]           a vector holds the results of two calls
```

## Steps

1. The first map is `(select-keys inv wanted)`.
2. The second map is `(apply dissoc inv wanted)`.
3. Return them together in a vector: `[first-map second-map]`.
