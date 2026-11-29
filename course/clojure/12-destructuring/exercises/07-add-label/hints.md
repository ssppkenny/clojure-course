**Tools:** `:as whole` binds the whole map. `:or {name "item"}` gives a default used when the key is missing. `assoc`
adds a key to a map.

```clojure
(defn describe [{:keys [colour size] :or {size :medium} :as thing}]
  (assoc thing :text (str colour " " size)))
(describe {:colour "red"})    ; => {:colour "red", :text "red :medium"}
```

## Steps

1. The parameter list is a map template: `{:keys [name qty] :or {name "item"} :as item}`.
2. Build the label text with `str`.
3. Return `(assoc item :label text)`.
