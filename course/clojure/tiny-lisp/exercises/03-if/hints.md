**Tools:** destructure `[head & more]` from the list and use `case` on `head`. The symbols in `case` are written without a quote.

```clojure
(case 'b a 1 b 2 3)    ; => 2
(let [[t a b] '(true 1)] [t a b])    ; => [true 1 nil]
```

## Steps

1. In the `seq?` case, first destructure `[head & more] expr`.
2. `quote` returns `(first more)`.
3. `if` takes `[test then else] more`, evaluates `test`, and evaluates just the chosen branch.
4. The default clause of the `case` is the call from before.
