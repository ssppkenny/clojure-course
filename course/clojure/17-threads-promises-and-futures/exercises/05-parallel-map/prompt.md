Write `parallel-map`, a parallel `map` for one collection: it starts a **future** for every item first, so that all the
work happens at the same time, and then returns the results, in order, by dereferencing the futures. Beware the laziness of
`map`.
