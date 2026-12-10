`run-all` takes a collection of functions of no arguments and returns a vector of their results, in order. It runs them one
after the other, so four jobs of 300 ms take more than a second. Make it run them in parallel with `pcalls`.
