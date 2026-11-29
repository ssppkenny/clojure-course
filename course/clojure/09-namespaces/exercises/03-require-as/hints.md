**Tools:** `(require '[some.namespace :as alias])` loads a namespace and gives it a
short name. Then `alias/function` calls things in it. Note the quote in front of the
vector. `clojure.string/upper-case` makes a string upper case.

```clojure
(require '[clojure.string :as s])
(s/reverse "abc")     ; => "cba"
```

## Steps

1. Write the `require` as its own top-level form, before the function.
2. Use `:as` with a short alias such as `string` or `s`.
3. In `shout`, call `(alias/upper-case s)` and join the `"!"` on with `str`.
