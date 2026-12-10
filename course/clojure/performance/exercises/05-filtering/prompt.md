Write `filtering`, your own version of the transducer that `(filter pred)` returns, without using `filter` or `remove`. It
takes a predicate and returns a transducer: a function from a reducing function `rf` to a new reducing function with three
arities. The two-argument arity passes the item on to `rf` only when the predicate is true.
