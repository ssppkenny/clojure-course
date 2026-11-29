**Tools:** a keyword is a function, so `:kind` can be the dispatch function. A method for the dispatch value
`:default` handles every value that has no method of its own.

```clojure
(defmulti describe-pet :kind)
(defmethod describe-pet :dog [pet] "A dog")
(defmethod describe-pet :default [pet] "Some pet")
```

## Steps

1. Write `(defmulti vehicle-description :kind)`.
2. Add one `defmethod` for each of the three named kinds.
3. Add a last `defmethod` whose dispatch value is `:default`.
4. Each method builds its string with `str` and the right key.
