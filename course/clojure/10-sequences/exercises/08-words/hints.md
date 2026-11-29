**Tools:** `(re-seq regex string)` returns a sequence of all the matches of the regular expression in the string.
`#"\w+"` matches a run of word characters.

```clojure
(re-seq #"\d+" "a1 b22 c333")     ; => ("1" "22" "333")
```

## Steps

1. Define `words` with one parameter.
2. Call `re-seq` with the regular expression literal `#"\w+"` and the string.
