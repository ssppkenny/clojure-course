`scale-fns` is defined. Write `tile-scale`, which takes a `mode`, a time `t`, a `tile` and the `mouse`, finds the function of that mode in `scale-fns` and calls it with `t`, `tile` and `mouse`. An unknown mode
acts like `:static`. Then write `frame`, which takes `mode`, `t`, a vector of `tiles` and the `mouse` and returns the **vector** of the scales of all the tiles, in order.
