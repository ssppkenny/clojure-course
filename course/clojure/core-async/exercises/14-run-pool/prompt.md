Write `run-pool`: run `(f item)` for every item using `n` worker threads, and
return a channel that delivers a vector of **all the results**. The order of the
results does not matter. No more than `n` calls to `f` may run at the same time.
