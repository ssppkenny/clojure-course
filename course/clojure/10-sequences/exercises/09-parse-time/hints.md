**Tools:** `(re-matches regex s)` only matches if the pattern covers the whole string. With groups in parentheses it returns
`[whole-match group1 group2]`, or `nil`. `parse-long` turns digits into a number. `\d{1,2}` means one or two digits.

```clojure
(re-matches #"(\d+)-(\d+)" "3-4")    ; => ["3-4" "3" "4"]
```

## Steps

1. Use the pattern `#"(\d{1,2}):(\d{2})"`.
2. Destructure the result: `(when-let [[_ h m] (re-matches ...)] ...)`.
3. Return `[(parse-long h) (parse-long m)]`.
