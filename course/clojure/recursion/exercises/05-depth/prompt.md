Write `depth`, which tells how deeply a structure of vectors is nested. A plain value has depth 0. A vector has depth one
more than its deepest item, so `[]` and `[1 2]` have depth 1, and `[1 [2 [3]]]` has depth 3.
