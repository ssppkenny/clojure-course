**Tools:** `clojure.data/diff` is not loaded by default. `require` it first, as a **separate top-level form** before the
function (a `require` inside the function body is too late for the compiler). `first` takes the first of the three parts.

```clojure
(require 'clojure.data)
(clojure.data/diff [1 2 3] [1 5 3])   ; => [[nil 2] [nil 5] [1 nil 3]]
```

## Steps

1. Put `(require 'clojure.data)` on its own, above the function.
2. Define `only-in-first` with two parameters.
3. Call `clojure.data/diff` on them and take the `first` of its result.
