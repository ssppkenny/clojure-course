The macro `unless` is given. Define `expanded` as what the macro call `(unless (> 1 2) :ok)` expands into, using
`macroexpand-1` on the **quoted** call. (Look at the result: it is exactly the code the compiler will see.)
