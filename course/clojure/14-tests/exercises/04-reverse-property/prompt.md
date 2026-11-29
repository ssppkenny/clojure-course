Write `check-reverse-twice`, a function of no arguments that uses `quick-check` to test
**100** random cases of this property: for every vector of integers `v`,
`(reverse (reverse v))` equals `v`. It returns the result map that `quick-check` gives.
