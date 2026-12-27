**Tools:** `vector?`, `first`, `second`, `filter`, `empty?`, recursion (`match-patterns` can call itself), `match-pattern` (defined).

```clojure
(vector? [:not {:a 1}])                ; => true
(vector? {:a 1})                       ; => false
(empty? [])                            ; => true
```

## Steps

1. Start from the joining version: `reduce` over the patterns, starting with `[bindings]`.
2. In the function of the `reduce`, look at the pattern: if it is a vector that starts with `:not`, it is a negation; otherwise it is a normal map pattern, handled as before.
3. For a negation, keep a binding `b` only when `(match-patterns [(second pattern)] facts b)` is empty: no fact matches the inner pattern under `b`.
