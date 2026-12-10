Write a macro `when-it`. It evaluates a test expression **once**. If the result is truthy, it runs the body with the name
`it` bound to that result and returns the body's value. Otherwise it returns `nil`.

```clojure
(when-it (re-find #"\d+" "room 42")
  (parse-long it))                   ; => 42
```
