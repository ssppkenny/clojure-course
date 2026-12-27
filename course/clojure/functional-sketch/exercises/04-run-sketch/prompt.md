You will write the loop that Quil keeps for you. `run-sketch` takes a map `{:setup f :update f :draw f}` and a number of frames `n`, and returns a **vector** of `n` drawings: the first is `draw` of the state from `setup`, the second is `draw` of the
state after one `update`, and so on. (Inside the function, `update` is the name of the function in the map, not the one of Clojure.)
