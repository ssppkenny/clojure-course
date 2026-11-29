Write the macro `my-or` with two parameters, `a` and `b`: it returns `a` if `a` is truthy, and otherwise `b`.
`a` must be evaluated **only once**, and `b` **only if needed**. Use a `let` with a generated symbol (`v#`) to
hold the value of `a`, so that it can never clash with a name in the code that calls the macro.
