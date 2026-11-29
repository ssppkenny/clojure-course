Write `split-by-type`: given a source channel `in` of maps like
`{:type :a :n 1}` and a collection of `types`, return a map from each type to a
channel (buffer 10) that receives only the values of that type.
