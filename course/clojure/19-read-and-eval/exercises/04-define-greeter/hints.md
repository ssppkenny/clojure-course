**Tools:** `(list 'defn name (vector 'x) body)` is the data for `(defn name [x] body)`. A string is its
own value, so you can put `message` straight into the code. `eval` runs the data as code, in the current
namespace.

```clojure
(eval (list 'def 'answer 42))
answer                           ; => 42
```

## Steps

1. Build the parameter vector: `(vector 'who)`.
2. Build the body: `(list 'str message " " 'who)`.
3. Build the definition: `(list 'defn fn-name params body)`, and `eval` it.
