**Tools:** `(.method object arg ...)` calls an instance method. Every Clojure string is a
`java.lang.String`, so its methods are available: `.toUpperCase`, `.length`, `.startsWith`.

```clojure
(.toLowerCase "ABC")           ; => "abc"
(.endsWith "Dune" "une")       ; => true
```

## Steps

1. Define `describe-title` with one parameter, `title`.
2. Return a vector: `[(.toUpperCase title) (.length title) (.startsWith title "The")]`.
