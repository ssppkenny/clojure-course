A `map` over a range realizes 32 items at a time, so asking for the first result runs the function 32 times. Write `unchunk`,
which takes any collection and returns a lazy sequence of the same items that is realized **one** item at a time. Use
`lazy-seq` and `cons`.
