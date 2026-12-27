Write `commands`, which takes an old state and a new state and returns a **vector of commands**: `[]` when `:heating?` is the same in both, `[[:heater :on]]` when it just
became true, and `[[:heater :off]]` when it just became false. The pure core decides, and the shell will do it.
