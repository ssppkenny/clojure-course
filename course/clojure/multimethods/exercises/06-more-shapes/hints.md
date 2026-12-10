**Tools:** `defmethod` adds to an existing multimethod from anywhere. Destructuring works in a method's parameters as in any
function.

```clojure
(defmethod area :ellipse [{:keys [a b]}] (* Math/PI a b))
```

## Steps

1. Write `(defmethod area :triangle [{:keys [base height]}] ...)`.
2. Its body is `(/ (* base height) 2)`.
3. The `:square` method multiplies `side` by itself.
