The helpers and `sample-tree` are already defined. Write `encode`, which takes a vector of letters and a tree, and returns the vector
of bits that spells them. The code of a letter is the path from the root to its leaf: 0 for left, 1 for right. To know which
way to go at a node, check which branch has the letter among its `tree-symbols`.
