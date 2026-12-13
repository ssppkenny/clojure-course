---
id: clojure/data-plain
title: Data as Plain Clojure
source: original
requires: [clojure/collections]
---
A lot of data work needs no special library. A file of records becomes a vector of maps, and the functions you already
know do the rest. This lesson goes through the usual steps: **read, convert, clean, summarize**. The next lessons show a
library for the same job, and this one shows what it is doing for you.

## Reading CSV

CSV is a text format with one record per line and commas between the fields. A field may itself contain a comma, if it is
quoted, so splitting lines by hand goes wrong sooner or later. The official `clojure.data.csv` library handles it:

```clojure
(require '[clojure.data.csv :as csv])

(def text "city,item,qty\nOslo,\"tea, green\",2\nRome,coffee,\n")

(csv/read-csv text)   ; => (["city" "item" "qty"] ["Oslo" "tea, green" "2"] ["Rome" "coffee" ""])
```

You get a lazy sequence of vectors of **strings**. The first vector is the header. Turn each other row into a map by
pairing the header with the row, using `zipmap`:

```clojure
(def table (csv/read-csv text))
(def header (map keyword (first table)))

(map #(zipmap header %) (rest table))
; => ({:city "Oslo", :item "tea, green", :qty "2"} {:city "Rome", :item "coffee", :qty ""})
```

## Converting the values

Everything is still text. `parse-long` and `parse-double` turn a string into a number, and give `nil` when the string isn't
one. That suits missing values well: an empty field becomes `nil`.

```clojure
(parse-long "42")       ; => 42
(parse-double "2.5")    ; => 2.5
(parse-long "")         ; => nil

(update {:qty "2"} :qty parse-long)   ; => {:qty 2}
```

## Cleaning

Real data has holes. Decide what each hole means: drop the record, or fill in a value.

```clojure
(def sales [{:city "Oslo" :amount 10} {:city "Rome" :amount nil} {:city "Oslo" :amount 5}])

(filter :amount sales)                       ; => ({:city "Oslo", :amount 10} {:city "Oslo", :amount 5})
(map #(update % :amount (fnil identity 0)) sales)
; => ({:city "Oslo", :amount 10} {:city "Rome", :amount 0} {:city "Oslo", :amount 5})
```

`(filter :amount sales)` works because a keyword is a function that looks itself up, and `nil` counts as false.

## Summarizing

Three functions cover most summaries. `frequencies` counts how often each value occurs. `group-by` collects records into
a map by some key. `update-vals` then turns each group into one number.

```clojure
(frequencies (map :city sales))              ; => {"Oslo" 2, "Rome" 1}

(def by-city (group-by :city (filter :amount sales)))
(update-vals by-city #(reduce + (map :amount %)))     ; => {"Oslo" 15}
```

To find the largest, sort the entries of that map by their value, which is the second part of each entry:

```clojure
(sort-by val > {"Oslo" 15 "Rome" 40})        ; => (["Rome" 40] ["Oslo" 15])
```

## Summary

Read CSV with `csv/read-csv`, make maps with `zipmap`, convert with `parse-long` and `parse-double`, remove or fill
missing values, and summarize with `frequencies`, `group-by` and `update-vals`. It all stays ordinary Clojure data.
