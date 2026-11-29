**Tools:** a function call is a list whose first item is the function's symbol. `(list x y z)`
builds a list, and a quote before a name gives the symbol itself: `'+` is the symbol, `+` is the function.

```clojure
(list 'inc 41)             ; => (inc 41), a list of data
(eval (list 'inc 41))      ; => 42
```

## Steps

1. Define `make-add-code` with two parameters, `a` and `b`.
2. Build the list with `list`: its first item is the **symbol** `'+`, then `a` and `b`.
3. Don't call `+` yourself: you want the code, not its result.
