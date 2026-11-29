**Tools:** a static method is `(Class/method args)` and a static field is `Class/field`.
`java.lang` classes such as `Math` and `Integer` need no import.

```clojure
(Math/abs -5)           ; => 5
Long/MAX_VALUE          ; => 9223372036854775807
```

## Steps

1. `hypotenuse`: `(Math/sqrt (+ (* a a) (* b b)))`.
2. `biggest-int` is `(def biggest-int Integer/MAX_VALUE)`.
3. `join-path`: `(str dir java.io.File/separator file)`.
