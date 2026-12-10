**Tools:** `sort-by` with a vector key compares the vectors item by item. To get "highest first" for a number inside that
vector, sort by its negative. `juxt` builds the vector: `(juxt f g)` returns `[(f x) (g x)]`.

```clojure
(sort-by (juxt :a :b) [{:a 2 :b 1} {:a 1 :b 5}])      ; => ({:a 1, :b 5} {:a 2, :b 1})
((juxt (comp - :a) :b) {:a 2 :b 1})                    ; => [-2 1]
```

## Steps

1. The sort key is `(juxt (comp - :points) :name)`.
2. Sort with `sort-by`, then `(mapv :name ...)`.
