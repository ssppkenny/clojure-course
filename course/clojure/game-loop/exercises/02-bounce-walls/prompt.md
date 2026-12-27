Write `bounce-walls`. The field has columns `0` to `width - 1` and rows from `0` down. If the ball's `:x` is below 0, put it at 0 and reverse `:dx`. If `:x` is `width` or more, put it at
`width - 1` and reverse `:dx`. If `:y` is below 0, put it at 0 and reverse `:dy`. A ball that is inside the field does not change. (The bottom is not a wall, it is where the paddle is.)
