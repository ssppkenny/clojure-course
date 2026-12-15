The helpers of the lesson (`make-leaf`, `leaf?`, `make-node` and the others) and `sample-tree` are already defined. Write `decode`, which
takes a vector of bits and a tree, and returns a vector of the letters they spell. A `0` goes left, a `1` goes right, and
every time a leaf is reached its letter is written down and the walk starts again at the root.
