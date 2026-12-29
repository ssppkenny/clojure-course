**Tools:** `dissoc`, `apply`.

```clojure
(dissoc {:a 1 :b 2 :c 3} :a :c)          ; => {:b 2}       keys as separate arguments
(apply dissoc {:a 1 :b 2 :c 3} [:a :c])  ; => {:b 2}       the same, with the keys in a vector
(apply + [1 2 3])                        ; => 6            apply puts the vector's items in as arguments
```

## Steps

1. `(apply f a b [x y])` calls `(f a b x y)`. So the map goes before the vector: `(apply dissoc inv items)`.
2. That is the whole function.
