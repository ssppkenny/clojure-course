Write an `fdef` for `find-item`: its arguments are a string `:name` and `:items` that is a collection of maps (use
`s/cat`). Then **instrument** the function with `st/instrument` so that calls with bad arguments throw an exception.
