**Tools:** `for` with two bindings and `:when`, `set`, `remove` with a set as the predicate, `vec`, `update` with `+`, `count`.

```clojure
(remove #{:a} [:a :b :a])                   ; => (:b)
(set (map second [[1 :x] [2 :x]]))          ; => #{:x}
(for [a [1 2] b [10 20] :when (= 20 (* a b))] [a b])     ; => ([1 10])
```

## Steps

1. `hits` is the list of pairs `[bullet enemy]` that overlap: `(for [b bullets e enemies :when (overlap? b e)] [b e])`.
2. `dead-b` is `(set (map first hits))` and `dead-e` is `(set (map second hits))`.
3. Remove them: `(vec (remove dead-b bullets))` and the same for the enemies.
4. Score: `(update world :score + (* 10 (count dead-e)))`.
