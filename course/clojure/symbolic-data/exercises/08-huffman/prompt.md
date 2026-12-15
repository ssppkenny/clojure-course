`encode`, `decode`, the tree helpers, and a message `report` (36 weather words, with `weather` giving how often each occurs) are already
defined. Write `huffman-tree`, which takes a vector of `[symbol weight]` pairs and builds a Huffman tree: make a leaf for each pair,
then repeatedly merge the two lightest trees into one node, until a single tree is left.
