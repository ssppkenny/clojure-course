Write `my-memoize`, a version of `memoize`: it takes a function `f` and returns a new function that
accepts any number of arguments, calls `f` only the **first** time for each distinct list of
arguments, and remembers the result in a private atom holding a map from the arguments to the
results.
