**Tools:** a single quote in front of a name stops Clojure from evaluating it, so you get the symbol itself. `str`
turns a symbol into a string.

```clojure
(def mood "calm")
(def a-symbol 'mood)       ; the symbol mood
(str 'mood)                ; => "mood"
```

## Steps

1. `the-symbol` is `def` of the quoted symbol: `'colour`.
2. `the-name` is `def` of `(str the-symbol)`.
3. Without the quote you would get `"teal"` instead.
