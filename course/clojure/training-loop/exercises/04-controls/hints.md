**Tools:** destructuring `{:keys [running? epoch history]}`, `peek` (the last item of a vector, `nil` for an empty one), `format` with `%d%%`, `Math/round`, `long`, `if-let` or `if`.

```clojure
(peek [1 2 3])                         ; => 3
(peek [])                              ; => nil
(format "%d%%" 75)                     ; => "75%"
(long (Math/round (* 100.0 0.75)))     ; => 75
```

## Steps

1. `last-acc` is `(peek history)`.
2. `pct` is `(if last-acc (format "%d%%" (long (Math/round (* 100.0 last-acc)))) "-")`.
3. `(str "Epoch " epoch ", accuracy " pct)`.
4. Put the three parts in the `:div` vector.
