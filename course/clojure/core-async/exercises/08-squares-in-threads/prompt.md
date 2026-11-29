`slow-square` blocks for 200 ms (think of a database call). Write
`squares-in-threads`: start one thread per item so all the work happens at once,
and return a channel that delivers a vector of the squares in the original order.
