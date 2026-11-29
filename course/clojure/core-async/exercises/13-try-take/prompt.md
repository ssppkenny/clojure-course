Write `try-take`: in a `go` block take one value from `ch`, apply `f` to it, and
deliver `{:ok result}`. If `f` throws, deliver `{:error message}` instead,
where `message` is the exception's message (`ex-message`).
