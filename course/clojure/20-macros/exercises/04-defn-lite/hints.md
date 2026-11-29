**Tools:** `~forms` inserts the **sequence** of body forms as one list, so `(+ a b)` becomes `((+ a b))` and Clojure tries to
call the result of `(+ a b)` as a function. `~@forms` splices the forms in. `macroexpand-1` shows the expansion of one macro
call.

```clojure
(macroexpand-1 '(defn-lite plus2 [a b] (+ a b)))
```

## Steps

1. Run `(macroexpand-1 '(defn-lite plus2 [a b] (+ a b)))` and look at the parentheses around `(+ a b)`.
2. The extra pair comes from inserting the body as a collection.
3. Change `~forms` into `~@forms`.
