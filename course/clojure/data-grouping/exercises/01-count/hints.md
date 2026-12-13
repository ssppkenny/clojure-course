**Tools:** `(tc/group-by ds [:col])`, then `(tc/aggregate {:name f})`; `tc/row-count` counts a group.

## Steps

1. Group by `[:customer]`.
2. Aggregate with `{:n tc/row-count}`.
