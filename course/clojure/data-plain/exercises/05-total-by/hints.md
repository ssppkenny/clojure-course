**Tools:** `group-by` collects the records of each city; `update-vals` turns each collection into a number.

```clojure
(update-vals {:a [1 2] :b [3]} #(reduce + %))    ; => {:a 3, :b 3}
```

## Steps

1. Group with `(group-by :city orders)`.
2. For one group, the sum is `(reduce + (map #(* (:qty %) (:price %)) group))`.
3. Apply that to every group with `update-vals`.
