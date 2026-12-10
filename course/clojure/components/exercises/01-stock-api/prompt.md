Write a stock component. `make-stock` returns `{:items (atom {})}`. `add-stock!` adds a quantity of an item. `stock` returns
the current map of item to quantity. `take-stock!` takes a quantity of an item if there is enough, and returns `:ok`, or
leaves the stock alone and returns `:not-enough`. Many threads will call `take-stock!` at once, so it must never hand out more
than there is.
