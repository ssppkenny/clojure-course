**Tools:** destructuring `{:keys [temp target heating?]}`, `if`, vectors and maps written out.

```clojure
(let [{:keys [a b]} {:a 1 :b 2}] [b a])      ; => [2 1]
[:p {:class "x"} "hi"]                        ; a vector, which is only data
```

## Steps

1. Take `temp`, `target` and `heating?` out of the state in the argument list.
2. Write the three `:p` vectors inside the `:div` vector.
3. The last one picks its class and its text with two `if`s on `heating?`.
