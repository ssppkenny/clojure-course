`wave` is defined. Write `scale-fns`, a **map** from a mode keyword to a function that takes `t`, a `tile` (with `:cx` and `:cy`) and a `mouse` (a vector `[mx my]`) and returns the scale.
`:static` always gives `1.0`. `:horizontal` gives `(wave t phase)` where the phase is the distance `|cx − mx|` divided by `10.0`. `:radial` gives `(wave t phase)` where the phase is the straight-line distance
from the centre of the tile to the mouse, divided by `10.0`.
