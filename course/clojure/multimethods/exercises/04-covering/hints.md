**Tools:** with `:hierarchy #'animals`, the multimethod uses `isa?` on that hierarchy, so a method for a parent serves all
its children. `(derive h child parent)` returns the hierarchy `h` with one more relationship.

```clojure
(-> (make-hierarchy) (derive :x/child :x/parent))
```

## Steps

1. Write `(defmethod covering :pet/mammal [_] :fur)` and the same for `:pet/bird`.
2. In the `->` that builds `animals`, add `(derive :pet/hamster :pet/mammal)`.
