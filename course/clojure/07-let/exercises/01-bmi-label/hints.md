**Tools:** `let` takes a vector of name/value pairs, then a body. The names exist only inside the `let`. Later names can
use earlier ones. `cond` picks the first true branch.

```clojure
(defn area [w h]
  (let [a (* w h)]
    (if (> a 100) :big :small)))
```

## Steps

1. Define the function with its two parameters.
2. Open a `let` that binds `metres` to `(/ cm 100.0)` and `index` to `(/ kg (* metres metres))`.
3. In the body, use `cond`: `(< index 18.5)` gives `"under"`, `(< index 25)` gives `"normal"`, `:else` gives `"over"`.
