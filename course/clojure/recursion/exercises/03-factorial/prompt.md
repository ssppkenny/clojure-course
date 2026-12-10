This `factorial` doesn't even compile: `Can only recur from tail position`. Rewrite it so that `recur` is in tail position,
by carrying the product in an accumulator. It must also give the right answer for large inputs such as `(factorial 25)`,
which is far larger than a `long` can hold.
