Add `(fn [params] body)`. It evaluates to a **closure**: a map with `:params`, `:body` and `:env`, where `:env` is the environment at the
moment the `fn` is evaluated. Then make `apply-fn` call a closure (a map) by evaluating its body in its saved environment,
extended with the parameters bound to the arguments. A primitive, an ordinary function, is still applied directly.
