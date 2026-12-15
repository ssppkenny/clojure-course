**Tools:** `loop` with the remaining bits, the current node, and the letters so far. A leaf is recognized by `leaf?`, and
its letter is `(:symbol node)`.

```clojure
(conj [:a] :b)    ; => [:a :b]
```

## Steps

1. Start the loop with `bits`, `tree` and `[]`.
2. If the node is a leaf, `recur` with the same bits, the root `tree`, and the letter added.
3. Else if there are no bits left, return the letters.
4. Otherwise move to `(:left node)` for 0 or `(:right node)` for 1, and use `(rest bits)`.
