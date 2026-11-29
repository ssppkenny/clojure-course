**Tools:** `assoc` works on a record exactly as on a map, and returns a record of the same type. A key that is not one of
the fields is just carried along as an extra.

```clojure
(defrecord Pet [name legs])
(assoc (->Pet "Rex" 4) :legs 3)             ; still a Pet
(count (assoc (->Pet "Rex" 4) :age 7))      ; => 3 (two fields and one extra)
```

## Steps

1. `taller` is `(assoc fern :height 55)`.
2. `with-pot` is `(assoc fern :pot "clay")`.
3. Leave `fern` itself as it is: nothing is ever modified in place.
