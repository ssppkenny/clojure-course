A maze is a vector of strings: `.` is open floor and `#` is a wall. Write `shortest-path`, which returns the smallest
number of steps from the top-left corner to the bottom-right corner, moving up, down, left or right, or `nil` if there is
no way through. `neighbours`, which returns the open squares next to a position `[row col]`, is given. Use breadth-first
search with a queue.
