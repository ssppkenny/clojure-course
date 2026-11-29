Write `start-once`: given a function `f` with no arguments, run it on a thread
**once**, and return a promise channel that delivers its result. Any number of
takers must get the same result, and `f` must not run again.
