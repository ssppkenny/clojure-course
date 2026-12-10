**Tools:** `(Clojure/var ns-name fn-name)` returns the var, which you can call like a function. `(Clojure/read "text")`
reads a string into Clojure data, for example a symbol. The starter
imports the class, so `Clojure/var` works; without the import you would write `clojure.java.api.Clojure/var`.

```clojure
((clojure.java.api.Clojure/var "clojure.core" "inc") 1)   ; => 2
(clojure.java.api.Clojure/read "clojure.set")             ; => clojure.set
```

## Steps

1. Get `require` with `(Clojure/var "clojure.core" "require")`.
2. Call it with the namespace as a symbol: `(Clojure/read ns-name)`.
3. Get the function with `(Clojure/var ns-name fn-name)` and `apply` it to `args`.
