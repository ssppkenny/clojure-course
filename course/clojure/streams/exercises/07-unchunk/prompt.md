`(map f (range 100))` calls `f` for 32 items even if you read only the first, because `range` is chunked. Write `unchunk`,
which takes a sequence and returns a lazy sequence of the same items, made **one at a time**.
