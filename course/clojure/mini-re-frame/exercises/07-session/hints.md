**Tools:** `format` with `%02d`, `quot`, `mod`.

```clojure
(format "%02d" 5)                  ; => "05"
(quot 65 60)                       ; => 1
(mod 65 60)                        ; => 5
```

## Steps

1. The minutes are `(quot seconds 60)`.
2. The seconds are `(mod seconds 60)`.
3. `(format "%02d:%02d" minutes seconds)`.
