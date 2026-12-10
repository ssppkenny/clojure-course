**Tools:** `(clojure.edn/read-string {:readers {'tag/name f}} text)` calls `f` on the value that follows each `#tag/name` and
uses its result. The tag in the map is a quoted symbol.

```clojure
(clojure.edn/read-string {:readers {'x/double (fn [n] (* 2 n))}} "#x/double 21")   ; => 42
```

## Steps

1. Pass an options map as the first argument to `clojure.edn/read-string`.
2. The readers are `{'shop/money (fn [cents] {:cents cents})}`.
