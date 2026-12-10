**Tools:** dispatch on `class` uses `isa?`, which follows Java's class and interface hierarchy. `Number` is the parent class
of all of Clojure's numbers, and every Clojure vector implements the interface `clojure.lang.IPersistentVector`.

```clojure
(isa? Double Number)                                   ; => true
(isa? (class [1]) clojure.lang.IPersistentVector)      ; => true
```

## Steps

1. Write `(defmethod show Number [n] (str "#" n))`.
2. Write a method for `clojure.lang.IPersistentVector` that uses `(count v)`.
