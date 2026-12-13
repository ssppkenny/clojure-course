---
id: clojure/data-grouping
title: Grouping and Joining
source: original
requires: [clojure/data-tables]
---
Two questions come up in nearly every analysis: "what is the total **per** something?" and "how do these two tables fit
together?"

## Grouping and aggregating

`tc/group-by` splits a dataset into groups. `tc/aggregate` turns every group into **one row**. The second argument of
`aggregate` is a map: each key names a result column, and each function computes its value from the dataset of one group.

```clojure
(require '[tablecloth.api :as tc])

(def orders (tc/dataset {:customer ["Ann" "Bo" "Ann" "Cy"]
                         :amount   [30 10 20 50]}))

(-> orders
    (tc/group-by [:customer])
    (tc/aggregate {:orders tc/row-count
                   :total  #(reduce + (% :amount))})
    (tc/rows :as-maps))
; => [{:customer "Ann", :orders 2, :total 50} {:customer "Bo", :orders 1, :total 10} {:customer "Cy", :orders 1, :total 50}]
```

Inside those functions, `%` is a small dataset holding one group, so `(% :amount)` is that group's column.

Give `group-by` a **vector** of column names, as above, and the result keeps a column of that name. With a bare keyword,
`(tc/group-by orders :customer)`, the column is called `:$group-name` instead.

The result of `aggregate` is an ordinary dataset, so you can sort it, filter it or add columns to it.

## Joining two tables

A **join** combines rows of two datasets that have the same value in some column. The two datasets come first, then the
column.

```clojure
(def cities (tc/dataset {:customer ["Ann" "Bo"] :city ["Oslo" "Rome"]}))

(tc/inner-join orders cities :customer)   ; only the rows that match on both sides
(tc/left-join  orders cities :customer)   ; every order; no match leaves the city empty
(tc/anti-join  orders cities :customer)   ; the orders that have NO match
```

`Cy` has no city, so an inner join drops Cy's order, a left join keeps it with a missing city, and an anti-join returns
only that order. A left join also adds the right table's key column, named `:right.customer`.

A join does not promise to keep the rows in order. If the order matters, sort afterwards.

## Removing duplicates and stacking

```clojure
(tc/unique-by orders :customer)    ; the first row of each customer
(tc/concat orders orders)          ; the rows of one below the rows of the other
```

## Summary

`(tc/group-by ds [:col])` followed by `(tc/aggregate {:name f})` gives one row per group. `inner-join`, `left-join` and
`anti-join` take both datasets and then the column. `unique-by` removes repeats and `concat` stacks tables.
