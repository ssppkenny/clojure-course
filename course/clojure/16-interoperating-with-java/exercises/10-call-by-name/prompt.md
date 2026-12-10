Java code reaches Clojure functions through the class `clojure.java.api.Clojure`. Use it from Clojure to write
`call-by-name`, which takes a namespace name and a function name as **strings**, plus arguments, and calls that function
with them. The namespace may not be loaded yet, so require it first, also through `Clojure/var`.

```clojure
(call-by-name "clojure.string" "upper-case" "hi")   ; => "HI"
```
