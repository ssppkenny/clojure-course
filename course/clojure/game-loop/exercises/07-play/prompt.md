`step` and `handle-input` are defined. Write `play`, which takes a starting state and a vector of **frames**; each frame is a vector of inputs (it may be empty). For each frame,
apply its inputs in order with `handle-input`, and then call `step` once. Return the state after the last frame.
