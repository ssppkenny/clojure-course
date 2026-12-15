Let `fn` take an optional name: `(fn name [params] body)`. Then a closure can call itself. In the `fn` clause, if the first item
after `fn` is a symbol, it is the name, followed by the params and the body; store it as `:name`. In `apply-fn`, add a binding from
the name to the closure itself to the environment of the call.
