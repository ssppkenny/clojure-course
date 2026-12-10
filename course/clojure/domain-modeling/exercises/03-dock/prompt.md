The whole state of the service is one map with index maps of `:stations` (each with a set of `:bikes` ids) and `:bikes` (each
with a `:status` and a `:station`). Write `dock`, a pure function that takes the state, a bike id and a station id, and returns
the new state: the bike id is in that station's `:bikes`, and the bike has `:status :docked` and `:station` set to the station
id.
