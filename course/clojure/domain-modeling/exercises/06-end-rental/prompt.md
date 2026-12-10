Write `end-rental`, which takes a rental, the bike it used, and the minute at which it ends. It returns a map with the new
`:rental` (with `:end` set and `:minutes` the time since its `:start`) and the new `:bike` (`:status :docked`, and its
`:battery` lower by one for every full 5 minutes, never below 0). It changes nothing else: it just returns new values.
