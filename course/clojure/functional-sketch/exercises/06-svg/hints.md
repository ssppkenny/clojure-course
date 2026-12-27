**Tools:** `case` on `(:op command)`, `str`, `into` with `map`.

```clojure
(str "hsl(" 240 ",50%,20%)")                     ; => "hsl(240,50%,20%)"
(into [:ul] (map (fn [x] [:li x])) [1 2])        ; => [:ul [:li 1] [:li 2]]
```

## Steps

1. `(case (:op c) :background [...] :circle [...] :line [...])`.
2. In each branch take the numbers from the command with `(:x c)`, `(:hue c)` and so on.
3. `->svg`: `(into [:svg {:viewBox "0 0 100 100"}] (map element) commands)`.
