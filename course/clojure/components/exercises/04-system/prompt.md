`start-order` is given. Write `start-system`, which starts every component of a system map in that order, and before
starting each one, puts its dependencies into it (already started) under their names. Then write `stop-system`, which stops
the components in the **reverse** order. Both return the new system map. The `Part` components in the code record when they
start and stop, in `log`.
