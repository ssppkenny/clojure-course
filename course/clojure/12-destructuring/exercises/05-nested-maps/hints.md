**Tools:** a nested template mirrors the nested map, with **value then key** all the way down:
`{{inner :b} :a}` binds `inner` to the `:b` value inside the `:a` map.

```clojure
(let [{{c :c} :b} {:b {:c 42}}]
  c)                                ; => 42
```

## Steps

1. The parameter list is a map template with three entries.
2. `name :name`, then `{code :code} :country`, then `{people :population} :stats`.
3. Build the string with `str`, putting the text and the three names together.
