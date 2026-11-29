**Tools:** a set literal is `#{...}`. `contains?` answers a set membership question with `true` or `false`. Using the
set as a function returns the value or `nil` instead.

```clojure
(contains? #{"a" "b"} "a")   ; => true
(#{"a" "b"} "c")             ; => nil
```

## Steps

1. Define `known-light?` with one parameter.
2. Write the set of the three strings inside the function.
3. Return `(contains? the-set light)`, which is always `true` or `false`.
