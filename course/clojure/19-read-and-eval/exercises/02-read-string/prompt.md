Write `parse`, which takes a string holding Clojure text and returns the **data** it describes, using
`read-string`. Nothing is evaluated: `(parse "(+ 1 2)")` is the three-element list `(+ 1 2)`, not `3`.
