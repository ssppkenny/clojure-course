**Tools:** `reduce`, `update`, `fnil`, `filter`, `into`, `pos?`, destructuring `{:keys [item qty]}`.

```clojure
(reduce (fn [m n] (update m :total (fnil + 0) n)) {} [1 2 3])   ; => {:total 6}
(into {} (filter (fn [[k v]] (pos? v))) {:a 1 :b 0})            ; => {:a 1}
((fn [{:keys [item qty]}] [item qty]) {:item :a :qty 2})        ; => [:a 2]
```

## Steps

1. Apply all the orders: `(reduce (fn [stock {:keys [item qty]}] (update stock item (fnil + 0) qty)) inv orders)`.
2. Remove the items that are not above 0: `(into {} (filter (fn [[_ n]] (pos? n))) stock)`.
3. Put the two steps in one function: let the result of the first be the input of the second, with `->>` or a `let`.
