**Tools:** `let`, `errors`, `map`, `concat`, `into`, `seq`, `boolean`.

```clojure
(into [:ul] (map (fn [e] [:li e]) ["a" "b"]))        ; => [:ul [:li "a"] [:li "b"]]
(boolean (seq []))                                   ; => false
(boolean (seq ["x"]))                                ; => true
```

## Steps

1. `errs` is `(errors form)`.
2. The error paragraphs: `(map (fn [e] [:p {:class "error"} e]) errs)`.
3. The button: `[:button {:disabled (boolean (seq errs))} "Add"]`.
4. `(into [:form {:class "add"}] (concat paragraphs [button]))`.
