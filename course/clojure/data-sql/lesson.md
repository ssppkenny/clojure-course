---
id: clojure/data-sql
title: SQL Queries with HoneySQL
source: original
requires: [clojure/data-plain]
---
Much data lives in databases, and databases speak SQL. Building SQL by gluing strings together is awkward and dangerous.
[HoneySQL](https://github.com/seancorfield/honeysql) takes another route: **a query is a Clojure map**, and one function
turns it into SQL.

## From a map to SQL

```clojure
(require '[honey.sql :as sql])

(sql/format {:select [:item :amount]
             :from   [:orders]
             :where  [:> :amount 10]})
; => ["SELECT item, amount FROM orders WHERE amount > ?" 10]
```

The result is a vector: the SQL text, then the values. The `10` is **not** pasted into the text. It travels separately
and takes the place of the `?`, so a value typed by a stranger can never turn into SQL:

```clojure
(sql/format {:select [:*] :from [:orders] :where [:= :customer "x' OR '1'='1"]})
; => ["SELECT * FROM orders WHERE customer = ?" "x' OR '1'='1"]
```

Keywords become names of columns and tables; strings and numbers become values.

## Running a query

The library [next.jdbc](https://github.com/seancorfield/next-jdbc) sends SQL to a database. Here the database is SQLite,
held in memory, so there is nothing to install. It disappears when the connection does.

```clojure
(require '[next.jdbc :as jdbc]
         '[next.jdbc.result-set :as rs])

(def db (jdbc/get-connection "jdbc:sqlite::memory:"))

(defn run [query]
  (jdbc/execute! db (sql/format query) {:builder-fn rs/as-unqualified-lower-maps}))
```

The last option makes each row an ordinary map with plain keys such as `:amount`.

## Creating and filling a table

```clojure
(run {:create-table :fruit
      :with-columns [[:name :text] [:price :integer] [:origin :text]]})

(run {:insert-into :fruit
      :values [{:name "apple" :price 3 :origin "Norway"}
               {:name "lemon" :price 5 :origin "Italy"}
               {:name "plum"  :price 4 :origin nil}]})

(run {:select [:*] :from [:fruit]})
; => [{:name "apple", :price 3, :origin "Norway"} {:name "lemon", :price 5, :origin "Italy"} {:name "plum", :price 4, :origin nil}]
```

The result is data, so `map`, `filter` and `reduce` work on it as usual.

## Filtering with `:where`

A condition is a vector with the **operator first**, as in Clojure:

```clojure
(run {:select [:name] :from [:fruit] :where [:> :price 3]})                 ; => [{:name "lemon"} {:name "plum"}]
(run {:select [:name] :from [:fruit] :where [:and [:> :price 3] [:< :price 5]]})   ; => [{:name "plum"}]
(run {:select [:name] :from [:fruit] :where [:in :name ["apple" "plum"]]})  ; => [{:name "apple"} {:name "plum"}]
(run {:select [:name] :from [:fruit] :where [:like :name "%on"]})           ; => [{:name "lemon"}]
(run {:select [:name] :from [:fruit] :where [:= :origin nil]})              ; => [{:name "plum"}]
```

Use `:or` and `:not` the same way. Comparing with `nil` becomes `IS NULL`, and `[:<> column nil]` becomes `IS NOT NULL`.

## Sorting and limiting

```clojure
(run {:select [:name :price] :from [:fruit] :order-by [[:price :desc]] :limit 2})
; => [{:name "lemon", :price 5} {:name "plum", :price 4}]
```

Without `:order-by`, a database makes no promise about the order of the rows. Each sort entry is `[column :asc]` or
`[column :desc]`, inside an outer vector.

## Building a query in steps

Because a query is a map, you can add to it with ordinary functions. `honey.sql.helpers` has one per clause, and each
takes the query first. `h/where` called twice joins the conditions with AND.

```clojure
(require '[honey.sql.helpers :as h])

(defn find-fruit [max-price origin]
  (cond-> {:select [:name] :from [:fruit]}
    max-price (h/where [:<= :price max-price])
    origin    (h/where [:= :origin origin])))

(run (find-fruit 4 nil))        ; => [{:name "apple"} {:name "plum"}]
(run (find-fruit nil "Italy"))  ; => [{:name "lemon"}]
```

## Changing data

```clojure
(run {:update :fruit :set {:price 6} :where [:= :name "lemon"]})
(run {:delete-from :fruit :where [:= :origin nil]})
(run {:select [:name :price] :from [:fruit]})
; => [{:name "apple", :price 3} {:name "lemon", :price 6}]
```

An update or delete without `:where` changes **every** row.

In the Scratchpad you can run all of this: paste the lines that create `db` and `run`, then write queries under them.

## Summary

A query is a map with keys such as `:select`, `:from`, `:where`, `:order-by` and `:limit`. `sql/format` turns it into SQL
with the values kept apart, and `jdbc/execute!` runs it. Conditions put the operator first.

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
