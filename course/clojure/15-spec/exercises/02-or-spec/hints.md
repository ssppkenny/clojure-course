**Tools:** `(s/or :tag1 pred1 :tag2 pred2)` matches a value that passes any one of the predicates. `s/conform` returns the match
as a `[tag value]` pair, which tells which branch matched.

```clojure
(def int-or-kw (s/or :int int? :kw keyword?))
(s/conform int-or-kw :a)     ; => [:kw :a]
```

## Steps

1. `number-or-text` is a `def` of `(s/or ...)`.
2. The first pair is `:number number?`.
3. The second pair is `:text string?`.
