`defn-lite` is meant to behave like a simple `defn`: `(defn-lite plus2 [a b] (+ a b))` defines a function `plus2`. But the
function it makes fails when called. Use `macroexpand-1` on a call to see what the macro produces, find the problem and fix
the macro.
