`slow-parse` blocks for 200 ms and returns a number, or `nil` if the text is
not a number. Write `parse-numbers`: parse all strings four at a time, drop the
ones that do not parse, and return a channel with a vector of the numbers in
the original order.
