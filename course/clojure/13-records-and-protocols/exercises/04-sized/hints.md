**Tools:** `(extend-protocol Proto Type1 (method [x] ...) Type2 (method [x] ...))` implements one protocol for several
types at once, wherever those types were defined. A type can be a record, or an existing class such as `String`.

```clojure
(defprotocol Shouter (shout [x]))
(extend-protocol Shouter
  String  (shout [s] (str s "!"))
  Long    (shout [n] (str n "!!!")))
```

## Steps

1. Start with `(extend-protocol Sized`.
2. Add `Plant` and then `(size [p] (:height p))`.
3. Add `String` and its method, using `count`.
4. Add `Long` and its method, which returns the number itself.
