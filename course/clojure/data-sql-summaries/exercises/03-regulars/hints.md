**Tools:** `:having` is a condition about a group, so it may use `[:count :*]`.

## Steps

1. Select `:customer`, group by `:customer`.
2. The condition is `[:>= [:count :*] n]`, under `:having`.
