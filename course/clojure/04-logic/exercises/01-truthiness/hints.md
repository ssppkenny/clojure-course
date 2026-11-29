**Tools:** `if` takes a condition, a "then" expression and an "else" expression.
In an `if`, only `false` and `nil` count as false. Everything else is true, even
`0`, `""` and `[]`.

```clojure
(if "hello" :yes :no)   ; => :yes
(if nil :yes :no)       ; => :no
```

## Steps

1. Define `truthiness` with one parameter.
2. Use the value itself as the condition of an `if`. Don't compare it with `true`.
3. The "then" leg is `:truthy`, the "else" leg is `:falsy`.
