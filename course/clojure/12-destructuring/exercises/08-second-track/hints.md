**Tools:** maps and vectors mix in the template just as in the data: a vector template inside a map entry, a map
template inside a vector.

```clojure
(let [{n :name [_ {t :title}] :items} {:name "X" :items [{:title "a"} {:title "b"}]}]
  [n t])                  ; => ["X" "b"]
```

## Steps

1. The outer template is a map: `album :album` and `[...] :tracks`.
2. The vector template skips the first track with `_` and destructures the second with a map template: `[_ {title :title}]`.
3. Join `album`, `": "` and `title` with `str`.
