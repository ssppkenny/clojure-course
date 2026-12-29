`clojure.string` is available as `str/`. Write `label-keys`. It takes `m`, a **map whose keys are keywords**, and returns a map with the **same values**, where each key is turned into an **upper-case string**: `:screws` becomes `"SCREWS"`.

`update-keys` does for keys what `update-vals` does for values: `(update-keys map f)`. For one key you need two steps: `name` turns a keyword into a string (`(name :screws)` is `"screws"`), and `str/upper-case` changes its case.

```clojure example
(label-keys {:screws 120 :nails 0})
; => {"SCREWS" 120, "NAILS" 0}

(label-keys {:wood-glue 4})
; => {"WOOD-GLUE" 4}

(name :screws)
; => "screws"

(str/upper-case "screws")
; => "SCREWS"
```
