**Tools:** `(import java.io.File)` makes the short name `File` available, with no quote. A constructor is `(File. path)`.
`(.getName file)` returns the last part of the path. The `import` must come before the code that uses the short name.

```clojure
(import java.util.Date)
(def epoch (Date. 0))
```

## Steps

1. Write `(import java.io.File)` on its own, above the function.
2. In `file-name`, make the object: `(File. path)`.
3. Call `.getName` on it.
