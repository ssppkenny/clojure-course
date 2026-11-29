**Tools:** a symbol with a slash, `namespace/name`, reaches a var in another namespace, whichever namespace is current.

```clojure
(ns zoo)
(def lions 3)

(ns cafe)
(defn menu [] (str zoo/lions " lions"))
```

## Steps

1. Stay under `(ns report)`: your function lives there.
2. Define `describe-length` with one parameter, `feet`.
3. Build the string with `str`: `feet`, `" ft = "`, `(units/feet->inches feet)`, `" in"`.
