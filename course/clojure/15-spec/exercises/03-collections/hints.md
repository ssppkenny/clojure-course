**Tools:** `(s/coll-of pred)` is a spec for a collection of items that all satisfy `pred`.
`(s/cat :tag1 pred1 :tag2 pred2 ...)` matches a sequence of items one after the other, each with its tag, and `conform`
returns a map from the tags to the matching items.

```clojure
(def pair (s/cat :k keyword? :v int?))
(s/conform pair [:a 1])      ; => {:k :a, :v 1}
```

## Steps

1. `coll-of-strings` is `(s/coll-of string?)`.
2. `name-score-pairs` is `(s/cat ...)` with four pairs: `:n1 string?`, `:s1 number?`, `:n2 string?`, `:s2 number?`.
