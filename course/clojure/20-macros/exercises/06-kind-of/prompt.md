`kind-of` is written as a macro, and so it can't be used with `map`: `(map kind-of [{} #{1} "x" 7])` fails with
`Can't take value of a macro`. There was never a reason for it to be a macro. Rewrite it as an ordinary **function** that
returns `:a-map`, `:a-set`, `:a-string` or `:no-idea`.
