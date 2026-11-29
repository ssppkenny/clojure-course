Write `run-in-thread`, which takes a function `f` of no arguments, starts a **new thread** that
calls it, and returns that thread (a `Thread` object). It must return at once, without waiting
for `f` to finish.
