Write `withdraw`, which takes a balance and an amount and returns the new balance. If the amount is more than the balance,
it must throw an `ex-info` exception with the message `"insufficient funds"` and the data `{:short-by n}`, where `n` is how
much is missing.
