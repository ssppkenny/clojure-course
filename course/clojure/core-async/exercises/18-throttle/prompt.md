Write `throttle`: given an input channel `in` and a number `ms`, return an
output channel. Every value from `in` is passed on in order, and after each one
the stage waits `ms` milliseconds before taking the next. When `in` is closed,
close `out`.
