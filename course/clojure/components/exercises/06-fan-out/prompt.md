Write `fan-out`, which takes a channel of events and a number `n`, and returns a vector of `n` new channels, each of which
receives **every** event from the input. When the input is closed, all the output channels close too. Use `mult` and `tap`.
