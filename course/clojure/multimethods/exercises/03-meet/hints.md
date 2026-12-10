**Tools:** a dispatch function can return a vector, and a method's dispatch value can be a vector too.

```clojure
(defmulti mix (fn [a b] [a b]))
(defmethod mix [:red :blue] [_ _] :purple)
```

## Steps

1. `(defmulti meet (fn [a b] [(:kind a) (:kind b)]))`.
2. Write methods for `[:cat :dog]`, `[:dog :cat]` and `[:dog :dog]`. Each takes two parameters.
3. Finish with a `:default` method.
