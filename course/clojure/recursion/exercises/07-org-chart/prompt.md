An organization chart is a tree of maps: each person has a `:name` and maybe a vector of `:reports`, the people who report
to them. Write `all-names`, which returns everyone's name, starting with the person given, then each report followed by
their own reports, in order (depth first).
