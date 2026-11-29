**Tools:** in a map template the **symbol comes first and the key second**: `{x :a}` binds `x` to the value of `:a`.

```clojure
(defn total [{width :w height :h}]
  (* width height))
(total {:w 3 :h 4})      ; => 12
```

## Steps

1. The parameter list is `[{town :city land :country}]`.
2. The body joins `town`, `", "` and `land` with `str`.
