**Tools:** `assoc-in`.

```clojure
(assoc-in {:a {:b 1}} [:a :b] 2)          ; => {:a {:b 2}}
(assoc-in {:a {:b 1}} [:a :c] 3)          ; => {:a {:b 1, :c 3}}    a new key at the end of the path
(assoc-in {} [:a :b] 1)                   ; => {:a {:b 1}}          missing levels appear
```

## Steps

1. The map is `user`, the path is `[:profile :address :city]`, the new value is `city`.
2. `(assoc-in user [:profile :address :city] city)`.
