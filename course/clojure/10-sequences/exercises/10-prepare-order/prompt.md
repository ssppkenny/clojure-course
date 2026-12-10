Write `prepare`, which takes an order map and returns it with these changes, each only when its condition holds: if
`:total` is 100 or more, add `:free-shipping true`. If `:express` is true, add 15 to `:total`. If there is a `:note`, add
`:needs-review true`. Use `cond->`, and base every condition on the order as it was given.
