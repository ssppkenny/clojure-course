Register specs for a bike: `:bike/model` is one of `:city`, `:cargo` and `:e-bike`, and `:bike/battery` is an integer from 0
to 100 (inclusive). `:bike/bike` is a map that requires both (as unqualified keys). Then write `make-bike`, which builds
`{:id id :model model :battery battery}` and throws an `ex-info` with the message `"invalid bike"` and the data
`{:problems (s/explain-data :bike/bike bike)}` if the bike is not valid.
