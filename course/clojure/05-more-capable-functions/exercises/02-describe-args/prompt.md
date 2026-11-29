Write `describe-args`, which takes one required argument and any number of extra
ones, and returns a map: `:first` is the required argument and `:others` is a
**vector** of the extra ones (an empty vector when there are none).
`(describe-args 1 2 3)` is `{:first 1 :others [2 3]}`.
