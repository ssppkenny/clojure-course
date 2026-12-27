`update-shape` is defined, and `setup` returns the first state `{:frame 0 :shapes [...]}` with two shapes. Write `update-state`, which takes a state and returns the next one: `:frame` grows by 1, and every shape in `:shapes` is
moved by `update-shape`. The shapes stay in a **vector**.
