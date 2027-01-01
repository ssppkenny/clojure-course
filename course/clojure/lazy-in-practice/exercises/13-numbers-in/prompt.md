Write `numbers-in`. It takes `tree`: either a **number**, or some other value, or a **vector** that may hold more vectors. It returns a **vector** of all the **numbers** inside it, at any depth, in the order they appear from left to right.

`tree-seq` walks a tree lazily and gives **every node**, including the branches. Its three arguments: a test for "may this node have children?" (`vector?`), a function that gives the children (`seq`), and the root. Then keep only the numbers with `number?`. `filterv` does the filtering and gives a vector.

```clojure example
(numbers-in [1 [2 [3 :x]] 4])
; => [1 2 3 4]

(numbers-in 7)
; => [7]

(tree-seq vector? seq [1 [2]])
; => ([1 [2]] 1 [2] 2)
```
