Write `make-tiles`, which takes `cols`, `rows` and the `size` of one tile (all numbers) and returns a **vector** of maps `{:col c :row r :cx cx :cy cy}`: one for each cell of the grid, row by row
(all of row 0 first, from left to right). The centre of the tile is `cx = c × size + size/2` and `cy = r × size + size/2`, as doubles (divide by `2.0`).
