**Tools:** `when-let` is `if-let` without an else leg: it returns `nil` when the value is falsy. `first` on a string
gives its first character, and `str` turns a character into a string.

```clojure
(str (first "Lisbon"))    ; => "L"
```

## Steps

1. Define `city-initial` with one parameter.
2. Use `when-let` binding `city` to `(:city person)`.
3. The body is `(str (first city))`.
