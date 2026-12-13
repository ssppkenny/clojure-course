**Tools:** `(filter :price orders)` keeps the orders that have one. `(fnil identity 1)` is a function that returns its
argument, or `1` when the argument is `nil`.

```clojure
(update {:qty nil} :qty (fnil identity 1))    ; => {:qty 1}
```

## Steps

1. Start a `->>` pipeline with `orders`.
2. Keep priced orders with `(filter :price)`.
3. Fill the quantity with `map` and `update`, then `vec`.
