Define `paid-totals`, a transducer that keeps only the orders that have `:paid` set to true and turns each one into its
`:total`. Then write `paid-sum`, which uses it with `transduce` to add up the paid totals of a collection of orders.
