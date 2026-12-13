---
id: clojure/data-sql-summaries
title: SQL: Grouping and Joining
source: original
requires: [clojure/data-sql]
---
The strength of a database is in summarizing and combining: totals per customer, orders with their city. In HoneySQL these
are a few more keys in the same map.

```clojure
(require '[honey.sql :as sql]
         '[next.jdbc :as jdbc]
         '[next.jdbc.result-set :as rs])

(def db (jdbc/get-connection "jdbc:sqlite::memory:"))

(defn run [query]
  (jdbc/execute! db (sql/format query) {:builder-fn rs/as-unqualified-lower-maps}))

(run {:create-table :fruit :with-columns [[:name :text] [:price :integer] [:origin :text]]})
(run {:insert-into :fruit
      :values [{:name "apple" :price 3 :origin "Norway"}
               {:name "lemon" :price 5 :origin "Italy"}
               {:name "plum"  :price 4 :origin "Italy"}]})
```

## Functions and names

An SQL function is a vector, `[:count :*]` or `[:sum :price]`. To give a result column a name, pair it with a keyword.
That makes two layers of brackets inside `:select`:

```clojure
(run {:select [[[:count :*] :n]
               [[:sum :price] :total]
               [[:max :price] :dearest]]
      :from [:fruit]})
; => [{:n 3, :total 12, :dearest 5}]
```

Read `[[:count :*] :n]` as "this expression, called `n`". The functions you will use most are `:count`, `:sum`, `:avg`,
`:min` and `:max`.

## Grouping

`:group-by` gives one result row for each value of a column, and the functions work within each group:

```clojure
(run {:select [:origin [[:count :*] :n]]
      :from [:fruit]
      :group-by [:origin]
      :order-by [[:n :desc]]})
; => [{:origin "Italy", :n 2} {:origin "Norway", :n 1}]
```

`:where` filters **rows before** grouping. `:having` filters **groups after** it, so it can use the functions:

```clojure
(run {:select [:origin]
      :from [:fruit]
      :group-by [:origin]
      :having [:> [:count :*] 1]})
; => [{:origin "Italy"}]
```

## Joining

A join combines the rows of two tables that agree on something. Give each table a short alias, `[:fruit :f]`, and say
which table a column belongs to with a dot, `:f.name`.

```clojure
(run {:create-table :countries :with-columns [[:country :text] [:code :text]]})
(run {:insert-into :countries :values [{:country "Italy" :code "IT"}]})

(run {:select [:f.name :c.code]
      :from [[:fruit :f]]
      :join [[:countries :c] [:= :f.origin :c.country]]
      :order-by [[:f.name :asc]]})
; => [{:name "lemon", :code "IT"} {:name "plum", :code "IT"}]
```

`:join` takes **pairs**: the table, then the condition. It keeps only rows that match. `:left-join`, written the same way,
keeps every row of the first table and fills the rest with `nil`:

```clojure
(run {:select [:f.name :c.code]
      :from [[:fruit :f]]
      :left-join [[:countries :c] [:= :f.origin :c.country]]
      :order-by [[:f.name :asc]]})
; => [{:name "apple", :code nil} {:name "lemon", :code "IT"} {:name "plum", :code "IT"}]
```

## A query inside a query

A map can stand where a value would. Here it computes the average that each row is compared with:

```clojure
(run {:select [:name]
      :from [:fruit]
      :where [:> :price {:select [[[:avg :price]]] :from [:fruit]}]})
; => [{:name "lemon"}]
```

## The order of work

The database reads a query in this order, whatever order you write the keys in: `:from` and joins, `:where`,
`:group-by`, `:having`, `:select`, `:order-by`, `:limit`.

## Summary

Name a function's result with `[[:sum :amount] :total]`. `:group-by` makes one row per group, `:having` filters groups,
`:join` and `:left-join` take a table and a condition, and a map inside a condition is a subquery.

The exercises share a small database. `orders`:

| id | customer | item | amount | shipped |
|---|---|---|---|---|
| 1 | Ann | tea | 30 | 2026-01-05 |
| 2 | Bo | jam | 10 | |
| 3 | Ann | coffee | 20 | 2026-01-09 |
| 4 | Cy | tea | 50 | |
| 5 | Bo | tea | 5 | 2026-02-01 |
| 6 | Ann | jam | 15 | |

and `customers`, with the columns `customer` and `city`: Ann in Oslo, Bo in Rome, Cy in Oslo, Dee in Bern.
