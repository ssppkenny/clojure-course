Queens are placed column by column. `placed` is a vector with the row of the queen in each earlier column, so the next queen
goes in column `(count placed)`. Write `safe?`, which takes `placed` and a `row`, and returns `true` when a queen in that row of
the next column would not be attacked by any earlier queen: not in the same row, and not on a diagonal.
