Write `handle-input`, which takes a state and an input (`:left` or `:right`) and returns the state with the paddle moved one column to the left or to the right. The paddle must stay in the field:
its `:x` is never below 0 and never above `width - w`. Any other input leaves the state as it is.
