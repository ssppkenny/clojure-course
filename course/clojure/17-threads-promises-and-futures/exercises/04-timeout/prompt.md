Write `wait-for`, which takes a promise (or future) and a number of milliseconds, and returns its value, waiting at most
that long, or `:gave-up` if no value arrives in time. Use `deref` with a timeout.
