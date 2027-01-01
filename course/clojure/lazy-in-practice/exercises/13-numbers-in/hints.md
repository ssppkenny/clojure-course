**Tools:** `tree-seq`, `filterv`, `number?`, `vector?`, `seq`.

```clojure
(filterv number? [1 :a 2])                 ; => [1 2]
(tree-seq vector? seq [[1] 2])             ; => ([[1] 2] [1] 1 2)
```

## Steps

1. All the nodes: `(tree-seq vector? seq tree)`.
2. Keep the numbers: `(filterv number? nodes)`.
