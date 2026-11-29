Write `define-greeter!`, which takes a **symbol** `fn-name` and a string `message`, and **defines a function**
of that name. The function takes `who` and returns the message, a space and `who`. Build the `defn` as a list
(with `list` and `vector`), then run it with `eval`: after `(define-greeter! 'hello "Hello")`,
`(hello "Mia")` is `"Hello Mia"`.
