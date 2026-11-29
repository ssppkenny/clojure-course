**Tools:** `{:keys [a b]}` binds the symbols `a` and `b` to the values of the keys `:a` and `:b`. It saves writing
`a :a b :b`.

```clojure
(defn area [{:keys [w h]}]
  (* w h))
(area {:w 3 :h 4})     ; => 12
```

## Steps

1. The parameter list is `[{:keys [name qty unit]}]`.
2. The body is a `str` of `name`, `": "`, `qty`, `" "` and `unit`.
