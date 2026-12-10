**Tools:** `(defmethod name dispatch-value [params] body)` adds a method. The dispatch value `:default` is used when no other
method matches.

```clojure
(defmulti sound :animal)
(defmethod sound :cow [_] "moo")
(defmethod sound :default [_] "?")
```

## Steps

1. Write one `defmethod shipping-cost` for each of `:standard`, `:express` and `:pickup`.
2. The `:express` method needs the order: `(+ 10 (* 2 (:kg order)))`.
3. Add `(defmethod shipping-cost :default [_] :unknown-method)`.
