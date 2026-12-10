Write `make-station`, a constructor for the `Station` record. It takes an id and a name, and the keyword options
`:capacity` (default `10`) and `:bikes` (a set of bike ids, default empty). A station can't hold more bikes than its
capacity: in that case throw an `ex-info` with the message `"station over capacity"`.
