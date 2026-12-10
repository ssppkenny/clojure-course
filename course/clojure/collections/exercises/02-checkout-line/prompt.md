Model a shop's checkout line as a persistent **queue**. `empty-line` is an empty queue. `join` adds a customer at the back.
`serve` returns a vector of two things: the customer at the front, and the line without them. Serving an empty line gives
`[nil line]`. The line must stay a queue the whole time.
