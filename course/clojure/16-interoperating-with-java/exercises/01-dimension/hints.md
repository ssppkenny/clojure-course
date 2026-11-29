**Tools:** `(ClassName. args)` calls a constructor. `(.-field object)` reads a public field. Here the class is
`java.awt.Dimension` and the constructor is `(java.awt.Dimension. width height)`.

```clojure
(def p (java.awt.Point. 3 4))
(.-x p)         ; => 3
```

## Steps

1. `size` is `(java.awt.Dimension. 10 20)`.
2. In `area`, read the fields with `(.-width d)` and `(.-height d)`: a dot **and a dash**.
3. Multiply them.
