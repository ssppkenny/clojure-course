An editor keeps its history as a vector of actions, newest last. Write `last-action`, which returns the newest action (or
`nil` if there is none), and `undo`, which returns the history without the newest action. An empty history stays empty.
Both must be fast for long histories, so use the stack functions, not `last` or `butlast`. `undo` must return a vector.
