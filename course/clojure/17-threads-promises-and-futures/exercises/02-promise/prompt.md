Write `compute-in-thread`, which takes a function `f` of no arguments, starts a thread that calls
it and **delivers the result to a promise**, and returns that promise at once. Dereferencing the
promise gives the result of `f`, waiting for it if necessary.
