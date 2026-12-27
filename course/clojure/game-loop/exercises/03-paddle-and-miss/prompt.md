The paddle is on the last row, `height - 1`, and covers the columns from `(:x paddle)` for `(:w paddle)` cells. Write two functions. `bounce-paddle`: if the ball is on the last row (or lower),
is going down (`:dy` positive) and its `:x` is under the paddle, then put the ball on the row above (`height - 2`), set `:dy` to `-1` and add 1 to `:score`; otherwise change nothing.
`check-miss`: if the ball is on the last row or lower and is still going down, set `:running?` to false; otherwise change nothing.
