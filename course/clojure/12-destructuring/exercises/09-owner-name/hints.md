**Tools:** destructuring only works in local bindings: function parameters and `let`. To define a var from a destructured
value, put a `let` inside the `def`.

```clojure
(def first-item
  (let [[x] [10 20]] x))         ; => 10
```

## Steps

1. Keep the `owner` map as it is.
2. Write `(def owner-name (let [...] ...))`.
3. The `let` binds the template `{n :name}` to `owner`, and its body is `n`.
