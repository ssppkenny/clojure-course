---
id: clojure/data-tables
title: Tables with Tablecloth
source: original
requires: [clojure/data-plain]
---
A vector of maps is fine for a few thousand records. For larger tables, and for less typing, there is
[Tablecloth](https://scicloj.github.io/noj/noj_book.tablecloth_table_processing.html). Its table is called a **dataset**:
data stored column by column, with a type for each column.

One rule covers its argument order: **the dataset comes first**. It is the "thing first" rule you know from `assoc` and
`update`, so datasets chain with `->`.

## Making a dataset

From a map of columns, or from a sequence of row maps:

```clojure
(require '[tablecloth.api :as tc])

(def people (tc/dataset {:name ["Ann" "Bo" "Cy"]
                         :age  [30 41 25]
                         :city ["Oslo" "Rome" "Oslo"]}))

(tc/row-count people)       ; => 3
(tc/column-names people)    ; => (:name :age :city)
```

`(tc/dataset [{:name "Ann" :age 30} {:name "Bo" :age 41}])` builds the same kind of thing from rows. A dataset prints as a
table. In the exercises, `tc` is already required.

## Getting data out

A dataset works like a map from column name to column, and a column works like a vector:

```clojure
(vec (people :age))         ; => [30 41 25]
(reduce + (:age people))    ; => 96
```

For rows as maps, ask for them:

```clojure
(tc/rows people :as-maps)
; => [{:name "Ann", :age 30, :city "Oslo"} {:name "Bo", :age 41, :city "Rome"} {:name "Cy", :age 25, :city "Oslo"}]
```

## Choosing columns and rows

```clojure
(tc/select-columns people [:name :age])          ; keep these columns
(tc/drop-columns people [:city])                 ; all but these
(tc/head people 2)                               ; the first 2 rows
(tc/select-rows people #(> (:age %) 28))         ; rows where the test is true
(tc/order-by people :age)                        ; sorted, youngest first
(tc/order-by people :age :desc)                  ; oldest first
```

The function given to `select-rows` receives **one row as a map**. Every operation returns a new dataset; `people` itself
never changes.

## Adding and renaming columns

`map-columns` computes a new column from other columns, row by row. You name the new column, list the source columns,
and give a function that takes their values as arguments:

```clojure
(tc/map-columns people :next-year [:age] inc)
(tc/map-columns people :label [:name :city] (fn [n c] (str n " from " c)))

(tc/add-column people :country "NO")             ; the same value in every row
(tc/rename-columns people {:age :years})
```

## Missing values

```clojure
(def marks (tc/dataset {:name ["Ann" "Bo"] :score [8 nil]}))

(vec ((tc/drop-missing marks :score) :name))                 ; => ["Ann"]
(vec ((tc/replace-missing marks :score :value 0) :score))    ; => [8 0]
```

## A pipeline

Since the dataset is always first, `->` reads from top to bottom:

```clojure
(-> people
    (tc/select-rows #(= "Oslo" (:city %)))
    (tc/order-by :age)
    (tc/select-columns [:name]))
```

## Summary

`tc/dataset` makes a table. `select-columns`, `select-rows`, `head`, `order-by`, `map-columns`, `rename-columns`,
`drop-missing` and `replace-missing` all take the dataset first and return a new one. `(ds :col)` gives a column, and
`(tc/rows ds :as-maps)` gives plain maps.
