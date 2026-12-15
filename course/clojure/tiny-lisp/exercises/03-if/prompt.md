The starter has the interpreter with calls. Add two **special forms**, which must look at the list before evaluating its parts:
`(quote x)` returns `x` unevaluated, and `(if test then else)` evaluates `test`, and then **only** one of `then` and `else`.
A missing `else` means `nil`.
