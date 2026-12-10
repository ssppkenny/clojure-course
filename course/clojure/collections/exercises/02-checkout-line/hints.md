**Tools:** the empty queue is `clojure.lang.PersistentQueue/EMPTY`. `conj` adds at the back, `peek` looks at the front,
and `pop` removes the front. `rest` would turn the queue into a plain sequence, so don't use it here.

```clojure
(def q (conj clojure.lang.PersistentQueue/EMPTY :a :b))
(peek q)          ; => :a
(seq (pop q))     ; => (:b)
```

## Steps

1. `(def empty-line clojure.lang.PersistentQueue/EMPTY)`.
2. `join` is `(conj line customer)`.
3. `serve` returns `[(peek line) (pop line)]`, but only when the line is not empty. Otherwise return `[nil line]`.
