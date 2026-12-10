**Tools:** implement `clojure.lang.Counted` (`count`), `clojure.lang.ILookup` (`valAt` with one and with two arguments
after `this`) and `clojure.lang.Seqable` (`seq`). `(vals m)` and `(apply + 0 ...)` add up the counts. `repeat` and `mapcat`
expand the items.

```clojure
(mapcat (fn [[item n]] (repeat n item)) {:a 2 :b 1})    ; => (:a :a :b)
```

## Steps

1. Start with `(deftype Bag [counts]` and list the three interfaces, each followed by its methods.
2. `(count [_] (apply + 0 (vals counts)))`.
3. `(valAt [_ item] (get counts item 0))` and `(valAt [_ item default] (get counts item default))`.
4. `(seq [_] (seq (mapcat (fn [[item n]] (repeat n item)) counts)))`. The outer `seq` makes an empty bag return `nil`.
