**Tools:** `case`, destructuring `[kind & args]`, `assoc`, `assoc-in`, `if-let`.

```clojure
(assoc-in {:steps [{:filter :a}]} [:steps 0 :params :level] 5)     ; => {:steps [{:filter :a, :params {:level 5}}]}
(let [[k & more] [:param 1 :level 90]] [k more])                   ; => [:param (1 :level 90)]
```

## Steps

1. `(case kind ...)` with `:preset`, `:param`, `:renderer` and a default that returns `settings`.
2. `:preset`: `(if-let [steps (presets (first args))] (assoc settings :steps steps) settings)`.
3. `:param`: take `[idx k v]` from `args` and use `(assoc-in settings [:steps idx :params k] v)`.
4. `:renderer`: `(assoc settings :renderer (first args))`.
