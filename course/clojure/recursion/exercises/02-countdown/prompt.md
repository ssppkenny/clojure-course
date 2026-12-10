`countdown` returns a vector from `n` down to 1, so `(countdown 3)` is `[3 2 1]`. It works for small numbers, but
`(countdown 200000)` blows the stack. Rewrite it with `loop` and `recur` and an accumulator vector so that it works for any
size.
