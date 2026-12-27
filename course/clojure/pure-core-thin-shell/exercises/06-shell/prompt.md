`update-state` and `view` are defined. Write `start!`, which takes an initial state, an update function, a view function and a `render!` function. It puts the state in an atom, draws
the first view right away (calls `(render! (view-fn init))`), adds a **watch** that calls `render!` with the view of each new state, and returns a function `dispatch!` of one argument, an event. `dispatch!`
applies `update-fn` to the state in the atom (with `swap!`), and returns `nil`.
